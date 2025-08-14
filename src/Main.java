import com.employeesystem.adapter.in.ui.EmployeeFrame;
import com.employeesystem.adapter.out.persistence.InMemoryEmployeeRepository;
import com.employeesystem.application.service.EmployeeService;
import com.employeesystem.domain.port.in.EmployeeUseCase;
import com.employeesystem.domain.port.out.EmployeeRepository;

import javax.swing.*;

/**
 * The main entry point for the Employee System application.
 * This class acts as the "Driving Adapter" in a Hexagonal Architecture.
 * It is responsible for initializing the application components and triggering the business logic.
 */
public class Main {
    public static void main(String[] args) {
        // --- Set a modern Look and Feel ---
        // This should be done before creating any Swing components for best results.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // --- Dependency Injection / Setup ---
        // In a real application, this would be handled by a framework like Spring or Guice.
        // Here, we are manually "wiring" our application together.

        // Easily switch between data sources by changing one line. This proves the architecture's value.
        EmployeeRepository employeeRepository = new InMemoryEmployeeRepository();

        EmployeeUseCase employeeService = new EmployeeService(employeeRepository);

        // --- Launch GUI ---
        // It's best practice to initialize Swing components on the Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> {
            // The frame is the new "Driving Adapter". We pass it the application service it needs to function.
            EmployeeFrame frame = new EmployeeFrame(employeeService);
            frame.setVisible(true);
        });
    }
}