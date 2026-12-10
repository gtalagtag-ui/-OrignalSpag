import java.util.ArrayList;
import java.util.Scanner;

class Course {
	private String courseCode;
	private int units;

	public Course(String courseCode, int units) {
		this.courseCode = courseCode.trim().toUpperCase();
		this.units = units;
	}

	public String getCourseCode() {
		return courseCode;
	}

	public int getUnits() {
		return units;
	}

	@Override
	public String toString() {
		return courseCode + "(" + units + " units)";
	}
}

interface UniversityEntityOperations {
	void registerToSystem();

	void enrollCourse(String courseCode, int units);
	void dropCourse(String courseCode);

	double calculateTuitionOrStipend();
	void processPayment(double amount);
	void applyScholarshipOrGrant(double value);

	void issueTranscriptOrRecord();
	void approveClearance();

	void displayRecord();
}

abstract class UniversityMember {
	private String id;  //private because of encapsulation, so that other classes cannot change this.
	private String fullName;

	public UniversityMember(String id, String fullName) {
		this.id = id;
		this.fullName = fullName;
	}

	public String getId() {
		return id;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
}

abstract class UniversityStudent extends UniversityMember {
	protected ArrayList<Course> enrolledCourses = new ArrayList<>();
	protected int totalUnits = 0;

	private double balance = 0.0;
	protected double totalPaid = 0.0; //

	public UniversityStudent(String id, String fullName) {   //constructor
		super(id, fullName);
	}

	public int getMaxUnits() {  //overridable method
		return 24;
	}

	protected void setBalance(double balance) {   //allows to update the balance
		this.balance = balance;
	}

	public double getBalance() { //allow other class to access the balance
		return balance;
	}

	protected boolean checkCleared() { //check if cleared(if no existing balance)
		return balance <= 0;
	}

	public void enrollCourse(String courseCode, int units) {

		if(units<=0) {
			System.out.println("[ERROR] Units must be positive");
			return;
		}  //if unit value is valid

		for (Course course : enrolledCourses) {
			if (course.getCourseCode().equalsIgnoreCase(courseCode)) {
				System.out.println("[ERROR] Already enrolled");
				return;
			}
		}

		if(totalUnits + units > getMaxUnits()) {
			System.out.println("[ERROR] Maximum units exceeded");
			return;
		}

		Course newCourse = new Course(courseCode, units);  //create new course object para sa user input
		enrolledCourses.add(newCourse);    //add the course to the student enrolled course
		totalUnits += units;   //update the students total units

		System.out.println("[ENROLL] Successfully enrolled in " + courseCode.toUpperCase());
	}

	public void dropCourse(String courseCode) {
		for (int i = 0; i < enrolledCourses.size(); i++) {
			Course course = enrolledCourses.get(i);

			if (course.getCourseCode().equalsIgnoreCase(courseCode)) {
				totalUnits -= course.getUnits();
				enrolledCourses.remove(i);

				System.out.println("[DROP] Successfully dropped " + courseCode.toUpperCase());
				return;
			}
		}

		System.out.println("[DROP] Course not found in enrolled courses.");
	}

}

class RegularUndergrad extends UniversityStudent implements UniversityEntityOperations {
	private String program;
	private double discountRate = 0.0;
	private boolean cleared = false;


	public RegularUndergrad(String id, String fullName, String program) {
		super(id, fullName);
		this.program = program;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Undergrad " + getFullName() + " (" + getId() + ") registered under " + program.toUpperCase());
	}

	@Override
	public int getMaxUnits() {
		return 24;
	}

	@Override
	public double calculateTuitionOrStipend() {
		double ratePerUnit = 1500.0;
		double miscFee = 4500.0;
		double gross = (totalUnits * ratePerUnit) + miscFee;
		double newbalance = gross - (gross*discountRate);

		newbalance -= totalPaid;

		if (newbalance < 0) {
			newbalance = 0;
		}

		setBalance(newbalance);
		return getBalance();
	}

	@Override
	public void processPayment(double amount) {
		if (amount <= 0) {
			System.out.println("[ERROR] Invalid payment amount.");
			return;
		}

		if (amount > getBalance()) {
			System.out.println("[ERROR] Payment exceeds remaining balance.");
			return;
		}

		totalPaid += amount;
		setBalance(getBalance() - amount);
		System.out.println("[BILLING] Payment of PHP " + amount + " received. Remaining balance: PHP " + getBalance());
	}

	@Override
	public void applyScholarshipOrGrant(double percentage) {
		if (percentage < 0 || percentage > 1) {
			System.out.println("[ERROR] Invalid discount percentage");
			return;
		}

		this.discountRate = percentage;

		System.out.println("[GRANT] Applied " + (percentage * 100) + "% discount to " + getFullName());
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== OFFICIAL RECORD: " + getFullName() + " [" + getId() + "] ===");
		System.out.println("Program: " + program + " | Units: " + totalUnits);
		System.out.println("Courses: " + enrolledCourses);
		System.out.println("Current Balance: PHP " + getBalance());
	}

	@Override
	public void approveClearance() {
		if (checkCleared()) {
			cleared = true;
			System.out.println("[CLEARANCE] " + getFullName() + " is CLEARED for exams.");
		} else {
			cleared = false;
			System.out.println("[CLEARANCE] HOLD: " + getFullName() + " still owes PHP " + getBalance());
		}
	}

	@Override
	public void displayRecord() {
		System.out.println("[UNDERGRAD] " + getId() + " - " + getFullName() + " (" + program.toUpperCase() + ")");
	}

}

class GraduateStudent extends UniversityStudent implements UniversityEntityOperations {
	private String thesisTopic;
	private double researchGrant = 0.0;
	private boolean cleared = false;

	public GraduateStudent(String id, String fullName, String thesisTopic) {
		super(id, fullName);
		this.thesisTopic = thesisTopic;
	}

	public void setThesisTopic (String thesisTopic) {
		this.thesisTopic = thesisTopic;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Grad Student " + getFullName() + " (" + getId() + ") | Thesis: " + thesisTopic);
	}

	@Override
	public int getMaxUnits() {
		return 12;
	}

	@Override
	public double calculateTuitionOrStipend() {
		double ratePerUnit = 2800.0;
		double labAndLibraryFee = 6000.0;
		double gross = (totalUnits * ratePerUnit) + labAndLibraryFee;
		double newbalance = gross - researchGrant;

		newbalance -= totalPaid;

		if (newbalance < 0) {
			newbalance = 0;
		}

		setBalance(newbalance);
		return getBalance();
	}

	@Override
	public void processPayment(double amount) {
		if (amount <= 0) {
			System.out.println("[ERROR] Invalid payment amount.");
			return;
		}

		if (amount > getBalance()) {
			System.out.println("[ERROR] Payment exceeds remaining balance.");
			return;
		}

		totalPaid += amount;
		setBalance(getBalance() - amount);  //get current balance and subtract to the amount
		System.out.println("[BILLING] Grad payment of PHP " + amount + " received. Remaining: PHP " + getBalance());
	}

	@Override
	public void applyScholarshipOrGrant(double flatAmount) {
		if (flatAmount < 0) {
			System.out.println("[ERROR] Research grant cannot be negative.");
			return;
		}

		this.researchGrant = flatAmount;
		System.out.println("[GRANT] Applied research grant of PHP " + flatAmount + " to " + getFullName());
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== GRADUATE RECORD: " + getFullName() + " [" + getId() + "] ===");
		System.out.println("Thesis: " + thesisTopic + " | Units: " + totalUnits);
		System.out.println("Courses: " + enrolledCourses);
		System.out.println("Current Balance: PHP " + getBalance());
	}

	@Override
	public void approveClearance() {
		if (checkCleared()) {
			cleared = true;
			System.out.println("[CLEARANCE] Grad student " + getFullName() + " is CLEARED.");
		} else {
			cleared = false;
			System.out.println("[CLEARANCE] HOLD: Balance remaining PHP " + getBalance());
		}
	}

	@Override
	public void displayRecord() {
		System.out.println("[GRAD] " + getId() + " - " + getFullName() + " (Thesis: " + thesisTopic + ")");
	}

}

class InternationalExchangeStudent extends UniversityStudent implements UniversityEntityOperations {
	private String homeUniversity;
	private String visaStatus;
	private double discountRate = 0.0;
	private boolean cleared = false;

	public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
		super(id, fullName);

		this.homeUniversity = homeUniversity;
		this.visaStatus = visaStatus.trim().toUpperCase();
	}

	public void setVisaStatus(String visaStatus) {
		this.visaStatus = visaStatus.trim().toUpperCase();
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Exchange Student " + getFullName() + " from " + homeUniversity + " (Visa: " + visaStatus + ")");
	}

	@Override
	public void enrollCourse(String courseCode, int units) {
		if (!visaStatus.equalsIgnoreCase("ACTIVE")) {
			System.out.println("[ERROR] Cannot enroll. Visa is not ACTIVE.");
			return;
		}
		super.enrollCourse(courseCode, units);
	}

	@Override
	public double calculateTuitionOrStipend() {
		double adminFee = 5000.0;
		double foreignStudentSurcharge = 7500.0;
		double gross = adminFee + foreignStudentSurcharge;
		double newbalance = gross - (foreignStudentSurcharge*discountRate);  //

		newbalance -= totalPaid;

		if (newbalance < 0) {
			newbalance = 0;
		}

		setBalance(newbalance);
		return getBalance();
	}

	@Override
	public void processPayment(double amount) {
		if (amount <= 0) {
			System.out.println("[ERROR] Invalid payment amount.");
			return;
		}

		if (amount > getBalance()) {
			System.out.println("[ERROR] Payment exceeds remaining balance.");
			return;
		}
		totalPaid += amount;
		setBalance(getBalance() - amount);
		System.out.println("[BILLING] Foreign wire/cash payment of PHP " + amount + ". Remaining: PHP " + getBalance());
	}

	@Override
	public void applyScholarshipOrGrant(double percentage) {
		if(percentage<0 || percentage>1) {
			System.out.println("[ERROR] Invalid discount percentage");
			return;
		}
		discountRate = percentage;
		System.out.println("[GRANT] Applied partner MOU discount to surcharge.");
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== EXCHANGE RECORD: " + getFullName() + " (" + homeUniversity + ") ===");
		System.out.println("Visa: " + visaStatus + " | Courses: " + enrolledCourses + " | Due: PHP " + getBalance());
	}

	@Override
	public void approveClearance() {
		if (checkCleared() && visaStatus.equalsIgnoreCase("ACTIVE")) {
			cleared = true;
			System.out.println("[CLEARANCE] Exchange student cleared for departure/exams.");
		} else {
			cleared = false;
			System.out.println("[CLEARANCE] HOLD: Check balance or visa status.");
		}
	}

	@Override
	public void displayRecord() {
		System.out.println("[EXCHANGE] " + getId() + " - " + getFullName() + " (" + homeUniversity + ")");
	}
}

class TeachingAssistant extends UniversityStudent implements UniversityEntityOperations {
	private String assignedCourse;
	private double tuitionBalance;
	private double monthlyStipend;
	private boolean cleared;

	public TeachingAssistant(String id, String fullName, String assignedCourse) {
		super(id, fullName);

		this.assignedCourse = assignedCourse;
		this.tuitionBalance= 0.0;
		this.monthlyStipend = 18000.0;
		this.cleared = false;
	}

	public String getAssignedCourse() {
		return assignedCourse;
	}

	public void setMonthlyStipend(double monthlyStipend) {
		this.monthlyStipend = monthlyStipend;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] Teaching Assistant " + getFullName() + " assigned to assist " + getAssignedCourse());
	}

	@Override
	public double calculateTuitionOrStipend() {
		double grossTuition = (totalUnits * 2800.0) + 6000.0;
		tuitionBalance = grossTuition - monthlyStipend;

		tuitionBalance -= totalPaid;

		if (tuitionBalance < 0) {
			tuitionBalance = 0;
		}
		setBalance(tuitionBalance);
		return tuitionBalance;
	}

	@Override
	public void processPayment(double amount) {
		if (amount <= 0) {
			System.out.println("[ERROR] Invalid payment amount.");
			return;
		}

		if (amount > tuitionBalance) {
			System.out.println("[ERROR] Payment exceeds remaining balance.");
			return;
		}
		totalPaid += amount;
		tuitionBalance -= amount;

		setBalance(tuitionBalance);
		System.out.println("[BILLING] TA Ledger adjusted by PHP " + amount + ". Net Balance: PHP " + tuitionBalance);
	}

	@Override
	public void applyScholarshipOrGrant(double percentage) {
		if (percentage < 0 || percentage > 1) {
			System.out.println("[ERROR] Invalid stipend increase percentage");
			return;
		}

		monthlyStipend += (monthlyStipend * percentage);
		System.out.println("[PAYROLL] Increased TA stipend to PHP " + monthlyStipend);
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== TA RECORD: " + getFullName() + " (Assisting: " + getAssignedCourse() + ") ===");
		System.out.println("Enrolled: " + enrolledCourses + " | Net Ledger: PHP " + tuitionBalance);
	}

	@Override
	public void approveClearance() {
		if (checkCleared()) {
			cleared = true;
			System.out.println("[CLEARANCE] TA " + getFullName() + " cleared.");
		} else {
			cleared = false;
			System.out.println("[CLEARANCE] HOLD: TA owes PHP " + getBalance());
		}
	}

	@Override
	public void displayRecord() {
		System.out.println("[TA] " + getId() + " - " + getFullName() + " (Assisting: " + getAssignedCourse().toUpperCase() + ")");
	}

}

class ExternalAuditor extends UniversityMember implements UniversityEntityOperations {
	private String organization;
	private ArrayList<String> auditedCourses;
	private double flatFeeBalance;
	private double discountRate = 0.0;
	private double totalPaid = 0.0;

	public ExternalAuditor(String id, String fullName, String organization) {
		super(id, fullName);

		this.organization = organization;
		this.auditedCourses = new ArrayList<>();
		this.flatFeeBalance = 0;
	}

	public String getOrganization() {
		return organization;
	}

	@Override
	public void registerToSystem() {
		System.out.println("[REG] External Auditor " + getFullName() + " from " + getOrganization());
	}

	@Override
	public void enrollCourse(String courseCode, int units) {
		courseCode = courseCode.trim().toUpperCase();

		for (String course : auditedCourses) {
			if (course.equalsIgnoreCase(courseCode)) {
				System.out.println("[AUDIT] Course already recorded");
				return;
			}
		}

		auditedCourses.add(courseCode);
		System.out.println("[AUDIT] Added " + courseCode + " to audit list.");
	}

	@Override
	public void dropCourse(String courseCode) {
		for (int i = 0; i < auditedCourses.size(); i++) {
			if (auditedCourses.get(i).equalsIgnoreCase(courseCode)) {
				auditedCourses.remove(i);
				System.out.println("[AUDIT] Removed " + courseCode.toUpperCase());
				return;
			}
		}

		System.out.println("[AUDIT] Course not found");
	}

	@Override
	public double calculateTuitionOrStipend() {
		double gross = auditedCourses.size() * 2000.0;
		flatFeeBalance = gross - (gross * discountRate);

		flatFeeBalance -= totalPaid;

		if (flatFeeBalance < 0) {
			flatFeeBalance = 0;
		}

		return flatFeeBalance;
	}

	@Override
	public void processPayment(double amount) {
		if (amount <= 0) {
			System.out.println("[ERROR] Invalid payment amount.");
			return;
		}

		if (amount > flatFeeBalance) {
			System.out.println("[ERROR] Payment exceeds remaining balance.");
			return;
		}

		totalPaid += amount;
		flatFeeBalance -= amount;
		System.out.println("[BILLING] Audit fee paid: PHP " + amount + ". Remaining: PHP " + flatFeeBalance);
	}

	@Override
	public void applyScholarshipOrGrant(double percentage) {
		if(percentage<0 || percentage>1) {
			System.out.println("[ERROR] Invalid discount");
			return;
		}

		discountRate = percentage;
		System.out.println("[BILLING] Corporate partner discount applied.");
	}

	@Override
	public void issueTranscriptOrRecord() {
		System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + getFullName() + " ===");
		System.out.println("Audited Courses: " + auditedCourses);
	}

	@Override
	public void approveClearance() {
		System.out.println("[CLEARANCE] Library/Campus pass " + (flatFeeBalance <= 0 ? "ACTIVE" : "SUSPENDED"));
	}

	@Override
	public void displayRecord() {
		System.out.println("[AUDITOR] " + getId() + " - " + getFullName() + " (" + getOrganization() + ")");
	}
}

public class UniversityLegacySystem {
	private static Scanner scanner = new Scanner(System.in);
	private static ArrayList<UniversityEntityOperations>database = new ArrayList<>();

	public static void main(String[] args) {
		database.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
		database.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
		database.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
		database.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
		database.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));

		boolean running = true;

		while (running) {
			System.out.println("\n=======================================================");
			System.out.println("   UNIVERSITY ENROLLMENT & BILLING SYSTEM (LEGACY v1)  ");
			System.out.println("=======================================================");
			System.out.println("1. List All Registered Records");
			System.out.println("2. Register New Person");
			System.out.println("3. Enroll Course");
			System.out.println("4. Drop Course");
			System.out.println("5. Assess Tuition / Billing & Apply Grant");
			System.out.println("6. Process Payment");
			System.out.println("7. View Official Record & Check Clearance");
			System.out.println("8. Special Administrative Update");
			System.out.println("0. Exit System");
			System.out.print("Select option: ");

			String choice = scanner.nextLine();

			switch (choice) {
			case "1": {
				if (database.isEmpty()) {
					System.out.println("[INFO] No registered records found.");

					break;
				}

				for (int i = 0; i < database.size(); i++) {
					UniversityEntityOperations entity = database.get(i);
					System.out.print(i + ": ");
					entity.displayRecord();
				}
				break;
			}

			case "2": {
				System.out.print("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
				String type = scanner.nextLine();

				System.out.print("Enter ID: ");
				String id = scanner.nextLine();

				System.out.print("Enter Full Name: ");
				String name = scanner.nextLine();

				if (id.trim().isEmpty() || name.trim().isEmpty()) {
					System.out.println("[ERROR] ID and Full Name cannot be empty.");

					break;
				}

				id=id.trim();
				name=name.trim();

				UniversityEntityOperations entity = null;  //to hold five entity objects

				switch(type) {
				case "1": {
					System.out.print("Enter Degree Program: ");
					String prog = scanner.nextLine();

					if (prog.trim().isEmpty()) {
						System.out.println("[ERROR] Degree program cannot be empty.");
						break;
					}

					entity = new RegularUndergrad(id, name, prog.trim());
					break;
				}

				case "2": {
					System.out.print("Enter Thesis Topic: ");
					String topic = scanner.nextLine();

					if (topic.trim().isEmpty()) {
						System.out.println("[ERROR] Thesis topic cannot be empty.");
						break;
					}

					entity = new GraduateStudent(id, name, topic.trim());
					break;
				}

				case "3": {
					System.out.print("Enter Home University: ");
					String uni = scanner.nextLine();

					if (uni.trim().isEmpty()) {
						System.out.println("[ERROR] Home university cannot be empty.");
						break;
					}

					System.out.print("Enter Visa Status (ACTIVE/EXPIRED): ");
					String visa = scanner.nextLine();
					visa = visa.trim();

					if (!visa.equalsIgnoreCase("ACTIVE") && !visa.equalsIgnoreCase("EXPIRED")) {
						System.out.println("[ERROR] Enter ACTIVE or EXPIRED only.");
						break;
					}

					entity = new InternationalExchangeStudent(id, name, uni.trim(), visa.trim().toUpperCase());
					break;
				}

				case "4": {
					System.out.print("Enter Assigned Course to Assist: ");
					String course = scanner.nextLine();

					if (course.trim().isEmpty()) {
						System.out.println("[ERROR] Assigned course cannot be empty.");
						break;
					}

					entity = new TeachingAssistant(id, name, course.trim());
					break;
				}

				case "5": {
					System.out.print("Enter External Organization: ");
					String org = scanner.nextLine();

					if (org.trim().isEmpty()) {
						System.out.println("[ERROR] Organization cannot be empty.");
						break;
					}

					entity = new ExternalAuditor(id, name, org.trim());
					break;
				}

				default:
					System.out.println("[ERROR] Invalid. Please enter a number from 1 to 5.");
					break;
				}

				if (entity != null) {  //check if an object is created b4 adding to database
					entity.registerToSystem();
					database.add(entity);
				}

				break;
			}

			case "3": {
				UniversityEntityOperations entity = selectEntity();

				if (entity != null) {
					System.out.print("Course Code (e.g., IT202): ");
					String code = scanner.nextLine();

					if(code.trim().isEmpty()) {
						System.out.println("[ERROR] Course code cannot be empty");
						break;
					}
					code=code.trim();

					System.out.print("Units: ");
					String input = scanner.nextLine();

					if (!input.matches("[0-9]+")) {
						System.out.println("[ERROR] Please enter a valid whole number.");
						break;
					}

					int units = Integer.parseInt(input);
					entity.enrollCourse(code, units);
				}

				break;
			}

			case "4": {
				UniversityEntityOperations entity = selectEntity();

				if (entity == null) {
					break;
				}

				System.out.print("Enter Course Code to Drop: ");
				String code = scanner.nextLine();

				if (code.trim().isEmpty()) {
					System.out.println("[ERROR] Course code cannot be empty.");
					break;
				}

				entity.dropCourse(code.trim());
				break;
			}

			case "5": {
				UniversityEntityOperations entity = selectEntity();

				if (entity != null) {
					double initialDue = entity.calculateTuitionOrStipend();
					System.out.println("[ASSESSMENT] Initial Computed Amount: PHP " + initialDue);
					System.out.print("Apply Grant/Discount? (y/n): ");

					if (scanner.nextLine().equalsIgnoreCase("y")) {
						if (entity instanceof GraduateStudent) {
							System.out.print("Enter flat research grant in PHP: ");
						} else if (entity instanceof TeachingAssistant) {
							System.out.print("Enter stipend increase rate (e.g., 0.20 for 20%): ");
						} else {
							System.out.print("Enter discount rate (e.g., 0.20 for 20%): ");
						}

						String input = scanner.nextLine();

						if (!input.matches("[0-9]+(\\.[0-9]+)?")) {
							System.out.println("[ERROR] Please enter a valid grant/discount amount.");
							break;
						}

						double val = Double.parseDouble(input);
						entity.applyScholarshipOrGrant(val);
						System.out.println("[ASSESSMENT] Updated Amount: PHP " + entity.calculateTuitionOrStipend());
					}
				}
				break;
			}

			case "6": {
				UniversityEntityOperations entity = selectEntity();

				if (entity == null) {
					break;
				}

				entity.calculateTuitionOrStipend();

				System.out.print("Enter Payment Amount (PHP): ");
				String input = scanner.nextLine();

				if (!input.matches("[0-9]+(\\.[0-9]+)?")) {
					System.out.println("[ERROR] Please enter a valid payment amount.");
					break;
				}

				double amt = Double.parseDouble(input);

				if (amt <= 0) {
					System.out.println("[ERROR] Amount must be greater than zero.");
					break;
				}

				entity.processPayment(amt);
				break;
			}


			case "7": {
				UniversityEntityOperations entity = selectEntity();

				if (entity != null) {
					entity.calculateTuitionOrStipend();
					entity.issueTranscriptOrRecord();
					entity.approveClearance();
				}

				break;
			}

			case "8": {
				UniversityEntityOperations target = selectEntity();

				if (target == null) {
					break;
				}

				System.out.println("\nSPECIAL ADMINISTRATIVE UPDATE");
				System.out.println("1. Update Thesis Topic (Grad Only)");
				System.out.println("2. Update Visa Status (Exchange Only)");
				System.out.println("3. Update Stipend Amount (TA Only)");
				System.out.print("Select update: ");

				String sub = scanner.nextLine();

				switch (sub) {

				case "1": {
					if (target instanceof GraduateStudent) {
						GraduateStudent grad = (GraduateStudent) target;

						System.out.print("New Thesis Topic: ");

						String topic=scanner.nextLine();

						if(topic.trim().isEmpty()) {
							System.out.println("[ERROR] Thesis cannot be empty");
							break;
						}
						grad.setThesisTopic(topic.trim());

						System.out.println("Updated successfully.");
					} else {
						System.out.println("[ERROR] Selected record is not a Graduate Student.");
					}

					break;
				}

				case "2": {
					if (target instanceof InternationalExchangeStudent) {
						InternationalExchangeStudent exchange = (InternationalExchangeStudent) target;

						System.out.print("New Visa Status: ");
						String status = scanner.nextLine();
						status = status.trim();

						if(status.trim().isEmpty()) {
							System.out.println("[ERROR] Visa status cannot be empty");
							break;
						}

						if (!status.equalsIgnoreCase("ACTIVE") && !status.equalsIgnoreCase("EXPIRED")) {
							System.out.println("[ERROR] Enter ACTIVE or EXPIRED only.");
							break;
						}

						exchange.setVisaStatus(status.trim());

						System.out.println("Updated successfully.");

					} else {
						System.out.println("[ERROR] Selected record is not an Exchange Student.");
					}

					break;
				}

				case "3": {
					if (target instanceof TeachingAssistant) {
						TeachingAssistant ta = (TeachingAssistant) target;

						System.out.print("New Monthly Stipend: ");
						String input = scanner.nextLine();

						if (!input.matches("[0-9]+(\\.[0-9]+)?")) {
							System.out.println("[ERROR] Please enter a valid stipend amount.");
							break;
						}

						double stipend = Double.parseDouble(input);

						ta.setMonthlyStipend(stipend);

						System.out.println("Updated successfully.");
					} else {
						System.out.println("[ERROR] Selected record is not a Teaching Assistant.");
					}

					break;
				}

				default: {
					System.out.println("[ERROR] Invalid. Please enter a number from 0 to 3.");
					break;
				}
				}

				break;
			}

			case "0": {
				running = false;
				System.out.println("Shutting down University Legacy System...");
				break;
			}

			default: {
				System.out.println("[ERROR] Invalid. Please enter a number from 0 to 8.");
				break;
			}

			}
		}

		scanner.close();

	}

	public static UniversityEntityOperations selectEntity() {

		if (database.isEmpty()) {
			System.out.println("[ERROR] No registered records available.");
			return null;
		}

		System.out.print("Enter Record Index (0 to " + (database.size() - 1) + "): ");

		String input=scanner.nextLine();
		if(!input.matches("[0-9]+")) {
			System.out.println("[ERROR] Please enter a valid number");
			return null;
		}
		int index=Integer.parseInt(input);

		if (index < 0 || index >= database.size()) {
			System.out.println("[ERROR] Invalid index.");
			return null;

		}

		return database.get(index);
	}
}

