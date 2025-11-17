import java.util.Scanner;
import java.text.DecimalFormat;

public class LoanExtraPaymentCalculator {

    // Helper to format money
    private static final DecimalFormat MONEY = new DecimalFormat("$###,###,##0.00");

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.println("=== Loan / Investment Calculator with Extra Monthly Payment ===");

        // Input
        System.out.print("Enter loan amount (principal): ");
        double principal = in.nextDouble();

        System.out.print("Enter annual interest rate (e.g., 5 for 5%): ");
        double annualRate = in.nextDouble();

        System.out.print("Enter term in years: ");
        int years = in.nextInt();

        System.out.print("Enter extra payment per month (0 if none): ");
        double extraPayment = in.nextDouble();

        int totalMonths = years * 12;
        double monthlyRate = annualRate / 100.0 / 12.0;

        // 1) Compute normal monthly payment (no extra), like Excel PMT
        double normalMonthlyPayment = computeMonthlyPayment(principal, monthlyRate, totalMonths);

        // 2) Simulate original schedule (no extra)
        ScheduleResult original = simulateSchedule(principal, monthlyRate, normalMonthlyPayment, 0.0);

        // 3) Simulate schedule WITH extra payment
        ScheduleResult withExtra = simulateSchedule(principal, monthlyRate, normalMonthlyPayment, extraPayment);

        // Output summary
        System.out.println("\n=== Summary ===");
        System.out.println("Loan Amount:          " + MONEY.format(principal));
        System.out.println("Annual Interest:      " + annualRate + "%");
        System.out.println("Term:                 " + years + " years (" + totalMonths + " months)");
        System.out.println("Base Monthly Payment: " + MONEY.format(normalMonthlyPayment));
        System.out.println("Extra Per Month:      " + MONEY.format(extraPayment));

        System.out.println("\n--- Original Schedule (no extra) ---");
        System.out.println("Total Interest Paid:  " + MONEY.format(original.totalInterest));
        System.out.println("Total Months:         " + original.months);

        System.out.println("\n--- With Extra Monthly Payment ---");
        System.out.println("Total Interest Paid:  " + MONEY.format(withExtra.totalInterest));
        System.out.println("Total Months:         " + withExtra.months);

        double interestSaved = original.totalInterest - withExtra.totalInterest;
        System.out.println("\nInterest Saved:       " + MONEY.format(interestSaved));

        in.close();
    }

    /**
     * Compute the standard fixed monthly payment (like Excel's PMT)
     */
    private static double computeMonthlyPayment(double principal, double monthlyRate, int months) {
        if (monthlyRate == 0) {
            // No interest case
            return principal / months;
        }
        double factor = Math.pow(1 + monthlyRate, months);
        return principal * (monthlyRate * factor) / (factor - 1);
    }

    /**
     * Simulate an amortization schedule until the balance is paid off.
     * Returns total interest paid and the number of months.
     */
    private static ScheduleResult simulateSchedule(double principal, double monthlyRate,
                                                   double basePayment, double extraPayment) {

        double balance = principal;
        double totalInterest = 0.0;
        int month = 0;

        // Safety check: if basePayment + extra <= interest, loop would never end
        if ((basePayment + extraPayment) <= (principal * monthlyRate)) {
            throw new IllegalArgumentException("Monthly payment + extra is too small to cover interest.");
        }

        while (balance > 0.0001) { // small epsilon to avoid floating point issues
            month++;
            double interest = balance * monthlyRate;
            double principalPaid = basePayment + extraPayment - interest;

            if (principalPaid > balance) {
                // Last payment, adjust so we don't overpay
                principalPaid = balance;
            }

            balance -= principalPaid;
            totalInterest += interest;

            // Optional: print first few months (comment out if you don't want this)
            // if (month <= 5) {
            //     System.out.println("Month " + month +
            //             " | Interest: " + MONEY.format(interest) +
            //             " | Principal: " + MONEY.format(principalPaid) +
            //             " | Balance: " + MONEY.format(balance));
            // }
        }

        ScheduleResult result = new ScheduleResult();
        result.totalInterest = totalInterest;
        result.months = month;
        return result;
    }

    // Simple result holder
    private static class ScheduleResult {
        double totalInterest;
        int months;
    }
}
