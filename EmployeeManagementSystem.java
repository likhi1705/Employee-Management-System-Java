import java.io.*;
import java.util.*;

/* ================= ENUM ================= */
enum Department {
    IT, HR, SALES, FINANCE
}

/* ================= CUSTOM EXCEPTION ================= */
class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException(String msg) {
        super(msg);
    }
}

/* ================= ABSTRACT CLASS ================= */
abstract class Employee implements Serializable {

    private static int idCounter = 100;
    protected int id;
    protected String name;
    protected Department department;

    public Employee(String name, Department department) {
        this.id = ++idCounter;   // auto-generated
        this.name = name;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Department getDepartment() {
        return department;
    }

    public abstract double calculateSalary();

    public void display() {
        System.out.printf("%d | %s | %s | %.2f%n",
                id, name, department, calculateSalary());
    }
}

/* ================= PERMANENT EMPLOYEE ================= */
class PermanentEmployee extends Employee {

    private double baseSalary;

    public PermanentEmployee(String name, Department dept, double salary) {
        super(name, dept);
        this.baseSalary = salary;
    }

    public void setBaseSalary(double salary) {
        this.baseSalary = salary;
    }

    @Override
    public double calculateSalary() {
        return baseSalary + 5000; // bonus
    }
}

/* ================= CONTRACT EMPLOYEE ================= */
class ContractEmployee extends Employee {

    private double hourlyPay;
    private int hours;

    public ContractEmployee(String name, Department dept, double pay, int hours) {
        super(name, dept);
        this.hourlyPay = pay;
        this.hours = hours;
    }

    public void setHourlyPay(double pay) {
        this.hourlyPay = pay;
    }

    @Override
    public double calculateSalary() {
        return hourlyPay * hours;
    }
}

/* ================= SERVICE CLASS ================= */
class EmployeeService {

    private HashMap<Integer, Employee> map = new HashMap<>();

    /* Add employee */
    public void addEmployee(Employee e) {
        map.put(e.getId(), e);
        System.out.println("Employee added. Generated ID: " + e.getId());
    }

    /* View all */
    public void viewEmployees() {
        if (map.isEmpty()) {
            System.out.println("No employees found");
            return;
        }
        System.out.println("ID | Name | Department | Salary");
        map.values().forEach(Employee::display);
    }

    /* Search by ID (internal use) */
    public Employee getById(int id) throws EmployeeNotFoundException {
        if (!map.containsKey(id))
            throw new EmployeeNotFoundException("Employee not found");
        return map.get(id);
    }

    /* Search by Name */
    public void searchByName(String name) {
        boolean found = false;
        for (Employee e : map.values()) {
            if (e.getName().equalsIgnoreCase(name)) {
                e.display();
                found = true;
            }
        }
        if (!found)
            System.out.println("No employee found with this name");
    }

    /* Search by Department */
    public void searchByDepartment(Department dept) {
        boolean found = false;
        for (Employee e : map.values()) {
            if (e.getDepartment() == dept) {
                e.display();
                found = true;
            }
        }
        if (!found)
            System.out.println("No employees in this department");
    }

    /* Update salary */
    public void updateSalary(int id, double newSalary)
            throws EmployeeNotFoundException {

        Employee e = getById(id);

        if (e instanceof PermanentEmployee pe) {
            pe.setBaseSalary(newSalary);
            System.out.println("Permanent employee salary updated");
        } else if (e instanceof ContractEmployee ce) {
            ce.setHourlyPay(newSalary);
            System.out.println("Contract employee hourly pay updated");
        }
    }

    /* Sort by salary */
    public void sortBySalary() {
        map.values().stream()
                .sorted(Comparator.comparingDouble(Employee::calculateSalary))
                .forEach(Employee::display);
    }

    /* Save to file */
    public void saveToFile() throws Exception {
        ObjectOutputStream out =
                new ObjectOutputStream(new FileOutputStream("employees.dat"));
        out.writeObject(map);
        out.close();
        System.out.println("Data saved");
    }

    /* Load from file */
    @SuppressWarnings("unchecked")
    public void loadFromFile() throws Exception {
        File f = new File("employees.dat");
        if (!f.exists()) return;

        ObjectInputStream in =
                new ObjectInputStream(new FileInputStream(f));
        map = (HashMap<Integer, Employee>) in.readObject();
        in.close();
    }
}

/* ================= MAIN CLASS ================= */
public class EmployeeManagementSystem {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        EmployeeService service = new EmployeeService();

        try {
            service.loadFromFile();
        } catch (Exception ignored) {}

        while (true) {
            System.out.println("""
            ----------------------------------
            1. Add Permanent Employee
            2. Add Contract Employee
            3. View All Employees
            4. Search by Name
            5. Search by Department
            6. Update Salary
            7. Sort by Salary
            8. Save Data
            9. Exit
            ----------------------------------
            """);

            System.out.print("Choose option: ");
            int choice = sc.nextInt();

            try {
                switch (choice) {

                    case 1 -> {
                        System.out.print("Name: ");
                        String name = sc.next();
                        System.out.print("Department (IT/HR/SALES/FINANCE): ");
                        Department dept =
                                Department.valueOf(sc.next().toUpperCase());
                        System.out.print("Base Salary: ");
                        double sal = sc.nextDouble();
                        service.addEmployee(
                                new PermanentEmployee(name, dept, sal));
                    }

                    case 2 -> {
                        System.out.print("Name: ");
                        String name = sc.next();
                        System.out.print("Department: ");
                        Department dept =
                                Department.valueOf(sc.next().toUpperCase());
                        System.out.print("Hourly Pay: ");
                        double pay = sc.nextDouble();
                        System.out.print("Hours: ");
                        int hrs = sc.nextInt();
                        service.addEmployee(
                                new ContractEmployee(name, dept, pay, hrs));
                    }

                    case 3 -> service.viewEmployees();

                    case 4 -> {
                        System.out.print("Enter Name: ");
                        service.searchByName(sc.next());
                    }

                    case 5 -> {
                        System.out.print("Enter Department: ");
                        Department d =
                                Department.valueOf(sc.next().toUpperCase());
                        service.searchByDepartment(d);
                    }

                    case 6 -> {
                        System.out.print("Enter Employee ID (shown above): ");
                        int id = sc.nextInt();
                        System.out.print("New Salary / Hourly Pay: ");
                        double ns = sc.nextDouble();
                        service.updateSalary(id, ns);
                    }

                    case 7 -> service.sortBySalary();

                    case 8 -> service.saveToFile();

                    case 9 -> {
                        System.out.println("Thank you!");
                        System.exit(0);
                    }

                    default -> System.out.println("Invalid choice");
                }

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
