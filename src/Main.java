import dataStore.UserDataSource;
import dataStore.UserLockRegistry;
import entities.MembershipTransitionLog;
import entities.membership.MembershipPlan;
import entities.membership.MembershipTier;
import entities.user.User;
import entities.user.UserMembershipDetails;
import entities.user.UserOrderSats;
import enums.Cohorts;
import exceptions.MembershipException;
import service.MembershipQuery;
import service.MembershipSubscriptionService;
import service.MembershipTransitionService;
import service.SchedularService;
import service.TierEvaluationService;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static config.MembershipPlans.ANNUALLY;
import static config.MembershipPlans.MONTHLY;
import static config.MembershipPlans.QUARTERLY;
import static config.MembershipTiers.GOLD;
import static config.MembershipTiers.PLATINUM;
import static config.MembershipTiers.SILVER;

public class Main {

    public static void main(String[] args) throws InterruptedException {

        printSection("0. Wire services and seed users");

        UserLockRegistry lockRegistry = new UserLockRegistry();
        MembershipQuery query = new MembershipQuery();
        TierEvaluationService tierEval = new TierEvaluationService(query, lockRegistry);
        MembershipSubscriptionService subSvc = new MembershipSubscriptionService(lockRegistry);
        MembershipTransitionService transSvc = new MembershipTransitionService(tierEval, lockRegistry);
        SchedularService scheduler = new SchedularService(tierEval);

        User alice = makeUser("u1", "Alice", 5, 1000);
        User bob = makeUser("u2", "Bob", 25, 9000);
        User charlie = makeUser("u3", "Charlie", 45, 18000);
        User dave = makeUser("u4", "Dave", 70, 30000);

        UserDataSource.saveUser(alice);
        UserDataSource.saveUser(bob);
        UserDataSource.saveUser(charlie);
        UserDataSource.saveUser(dave);
        System.out.println("Seeded 4 users: Alice (5/1000), Bob (25/9000), Charlie (45/18000), Dave (70/30000).");


        printSection("1. List plans, tiers, prices, benefits");
        listPlansAndTiers(query);


        printSection("2. Subscribe + ineligible failure");
        subSvc.subscribe(bob, SILVER, MONTHLY);
        subSvc.subscribe(dave, PLATINUM, ANNUALLY);
        tryDemo("alice -> PLATINUM (insufficient stats)",
                () -> subSvc.subscribe(alice, PLATINUM, MONTHLY));
        printMembership(bob);
        printMembership(dave);


        printSection("3. Upgrade flow");
        subSvc.subscribe(charlie, SILVER, QUARTERLY);
        transSvc.upgrade(charlie, GOLD);
        tryDemo("bob -> PLATINUM upgrade (insufficient stats)",
                () -> transSvc.upgrade(bob, PLATINUM));
        printMembership(charlie);


        printSection("4. Downgrade flow");
        transSvc.downgrade(dave, GOLD);
        printMembership(dave);
        printTransitionLog(dave);


        printSection("5. Cancel + status tracking");
        subSvc.cancelSubscription(bob);
        tryDemo("bob -> cancel twice (no active plan)",
                () -> subSvc.cancelSubscription(bob));
        printMembership(bob);
        printTransitionLog(bob);


        printSection("6. Scheduler auto-promotion / auto-demotion");
        bob.getOrderSats().setOrderCounts(50);
        bob.getOrderSats().setMonthlyOrderValue(20000);
        subSvc.subscribe(bob, SILVER, MONTHLY);
        System.out.println("Bob re-subscribed at SILVER with stats 50/20000.");

        scheduler.changeUsersTier();
        System.out.println("After scheduler tick #1 (should auto-promote Bob to GOLD):");
        printMembership(bob);

        bob.getOrderSats().setOrderCounts(80);
        bob.getOrderSats().setMonthlyOrderValue(35000);
        scheduler.changeUsersTier();
        System.out.println("After scheduler tick #2 (stats raised to 80/35000 -> PLATINUM):");
        printMembership(bob);

        bob.getOrderSats().setOrderCounts(10);
        bob.getOrderSats().setMonthlyOrderValue(2000);
        scheduler.changeUsersTier();
        System.out.println("After scheduler tick #3 (stats dropped to 10/2000 -> SILVER):");
        printMembership(bob);
        printTransitionLog(bob);


        printSection("7. Membership expiry via scheduler");
        charlie.getMemberShipDetails().setEndDate(LocalDate.now().minusDays(1));
        System.out.println("Forced Charlie's endDate to " + charlie.getMemberShipDetails().getEndDate() + ".");
        scheduler.expireTransition();
        printMembership(charlie);
        printTransitionLog(charlie);


        printSection("8. Concurrent subscribe stress test");
        runConcurrencyStressTest(subSvc);


        printSection("Demo complete");
    }

    private static User makeUser(String id, String name, int orderCount, int monthlyValue) {
        UserOrderSats stats = UserOrderSats.builder()
                .orderCounts(orderCount)
                .monthlyOrderValue(monthlyValue)
                .cohort(Cohorts.DEFAULT)
                .build();
        return User.builder()
                .id(id)
                .name(name)
                .email(name.toLowerCase() + "@example.com")
                .phone("+91-99999")
                .orderSats(stats)
                .build();
    }

    private static void listPlansAndTiers(MembershipQuery query) {
        List<MembershipTier> tiers = query.getAllMembershipTiers();
        List<MembershipPlan> plans = List.of(MONTHLY, QUARTERLY, ANNUALLY);
        for (MembershipTier tier : tiers) {
            System.out.println("Tier: " + tier.getName()
                    + " (rank=" + tier.getRank()
                    + ", baseMonthlyPrice=" + tier.getBaseMonthlyPrice() + ")");
            System.out.println("  earlyAccessToSale=" + tier.getAccessBenefit().isEarlyAccessToSale()
                    + ", extraDiscountPercent=" + tier.getDiscountBenefit().getExtraDiscountPercent()
                    + ", freeDeliveryThreshold=" + tier.getDeliveryBenefit().getFreeDeliveryThreshold()
                    + ", prioritySupport=" + tier.getSupportBenefit().isPrioritySupport());
            for (MembershipPlan plan : plans) {
                String planName = plan.getDuration() == 1 ? "MONTHLY"
                        : plan.getDuration() == 3 ? "QUARTERLY" : "ANNUALLY";
                System.out.println("    plan=" + planName
                        + " duration=" + plan.getDuration() + "mo"
                        + " totalPrice=" + query.getMembershipPlanPrice(tier, plan));
            }
        }
    }

    private static void printMembership(User u) {
        UserMembershipDetails d = u.getMemberShipDetails();
        if (d == null) {
            System.out.println(u.getName() + ": no membership");
            return;
        }
        System.out.println(u.getName()
                + " | tier=" + d.getTier().getName()
                + " | planDuration=" + d.getPlan().getDuration() + "mo"
                + " | " + d.getStartDate() + " -> " + d.getEndDate()
                + " | status=" + d.getStatus()
                + " | logEntries=" + d.getTransitionLog().size());
    }

    private static void printTransitionLog(User u) {
        UserMembershipDetails d = u.getMemberShipDetails();
        if (d == null) return;
        System.out.println("  " + u.getName() + " transition log:");
        for (MembershipTransitionLog log : d.getTransitionLog()) {
            String oldTier = log.getOldMembershipTier() == null ? "-" : log.getOldMembershipTier().getName();
            String newTier = log.getNewMembershipTier() == null ? "-" : log.getNewMembershipTier().getName();
            System.out.println("    " + log.getTransitionTime()
                    + " | " + oldTier + " -> " + newTier
                    + " | " + log.getReason());
        }
    }

    private static void tryDemo(String label, Runnable r) {
        try {
            r.run();
        } catch (MembershipException e) {
            System.out.println("[expected failure] " + label + ": " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("[unexpected failure] " + label + ": " + e);
        }
    }

    private static void runConcurrencyStressTest(MembershipSubscriptionService subSvc) throws InterruptedException {
        int threadCount = 10;
        User eve = makeUser("u-eve", "Eve", 50, 20000);
        UserDataSource.saveUser(eve);

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    subSvc.subscribe(eve, GOLD, MONTHLY);
                    successes.incrementAndGet();
                } catch (MembershipException e) {
                    failures.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        startGate.countDown();
        done.await();
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("Concurrent subscribe on Eve: "
                + successes.get() + " successes, "
                + failures.get() + " failures (expected: 1 / 9).");
        printMembership(eve);
    }

    private static void printSection(String title) {
        System.out.println("\n==== " + title + " ====");
    }
}
