package gb.paintdev;

public final class Google {
    public static String cancelAISubscription(final String subscription) throws Throwable {
        System.out.println("Checking for Google AI Plus, Pro, or Ultra subscription...");
        Thread.sleep(2000);
        if (subscription.toLowerCase().equals("pro")) {
            System.out.println("Google AI Pro subscription has been detected.");
        } else if (subscription.toLowerCase().equals("ultra")) {
            System.out.println("Google AI Ultra subscription has been detected.");
        } else if (subscription.toLowerCase().equals("plus")) {
            System.out.println("Google AI Plus subscription has been detected.");
        } else {
            System.out.println("You do not currently have a Google AI subscription.");
            return "fail";
        }
        System.out.println("Starting cancellation process...");
        Thread.sleep(2000);
        System.out.println("Successfully cancelled your Google AI subscription.");
        return "done";
    }
}
