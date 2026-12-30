package gb.paintdev;

public final class Claude {
    public static String buySubscription(final String subscription) throws Throwable {
            System.out.println("Checking Claude AI subscription index...");
            Thread.sleep(2000);
            if (subscription.toLowerCase().equals("pro")) {
                System.out.println("Claude Pro subscription has been chosen.");
            } else if (subscription.toLowerCase().equals("max")) {
                System.out.println("Claude Max subscription has been chosen.");
            } else if (subscription.toLowerCase().equals("ultra")) {
                System.out.println("Claude Ultra subscription has been chosen.");
            } else {
                System.out.println("Invalid subscription " + subscription + ".");
                return "fail";
            }
            System.out.println("Starting subscription process...");
            Thread.sleep(2000);
            System.out.println("Successfully purchased Claude " + subscription.toLowerCase() + " subscription.");
            return "done";
    }
}