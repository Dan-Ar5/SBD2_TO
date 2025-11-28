package com.library;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

import com.library.auth.controller.AuthController;
import com.library.auth.repository.activation.ActivationTokenRepository;
import com.library.auth.repository.activation.IActivationTokenRepository;
import com.library.auth.repository.password.IPasswordResetTokenRepository;
import com.library.auth.repository.password.PasswordResetTokenRepository;
import com.library.auth.repository.revoked.IRevokedTokenRepository;
import com.library.auth.repository.revoked.RevokedTokenRepository;
import com.library.auth.security.AuthMiddleware;
import com.library.auth.security.JwtTokenService;
import com.library.auth.service.AuthService;
import com.library.common.config.Config;
<<<<<<< HEAD
//import com.library.common.db.DBInitializer;
import com.library.common.http.Router;
import com.library.reports.controller.ReportController;
=======
import com.library.common.http.Router;
import com.library.loans.repository.ILoanRepository;
import com.library.loans.repository.LoanRepository;
import com.library.users.controller.UserController;
import com.library.users.repository.ISuspensionRepository;
import com.library.users.repository.IUserRepository;
import com.library.users.repository.SuspensionRepository;
import com.library.users.repository.UserRepository;
import com.library.users.service.UserService;
>>>>>>> sdiazt
import com.sun.net.httpserver.HttpServer;

public class App {
    public static void main(String[] args) {
        try {
            // Load configuration values
            String host = Config.get("server.host", "localhost");
            int port = Config.getInt("server.port", 8080);

<<<<<<< HEAD
            // Initialize database
            //DBInitializer.initialize();
=======
            JwtTokenService jwtTokenService = new JwtTokenService();
            AuthMiddleware authMiddleware = new AuthMiddleware(jwtTokenService);

            IUserRepository userRepo = new UserRepository();
            IActivationTokenRepository activationRepo = new ActivationTokenRepository();
            IPasswordResetTokenRepository resetRepo = new PasswordResetTokenRepository();
            IRevokedTokenRepository revokedRepo = new RevokedTokenRepository();
            ISuspensionRepository suspensionRepo = new SuspensionRepository();
            ILoanRepository loanRepo = new LoanRepository();

            AuthService authService = new AuthService(userRepo, activationRepo, resetRepo, revokedRepo, jwtTokenService);
            UserService userService = new UserService(userRepo, loanRepo, suspensionRepo);

            AuthController authController = new AuthController(authService, authMiddleware);
            UserController userController = new UserController(userService, authMiddleware);
>>>>>>> sdiazt

            // Create HTTP server
            HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);

            // Register routes
            Router.registerRoutes(server, authController, userController);

            server.setExecutor(Executors.newFixedThreadPool(10));
            server.start();

            System.out.println("Starting server at http://" + host + ":" + port);
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
     // Método para registrar rutas del módulo de reportes
    public static void registerReportRoutes(HttpServer server) {
        ReportController reportController = new ReportController();
        server.createContext("/api/reports/top-books", reportController);
        server.createContext("/api/reports/top-users", reportController);
        server.createContext("/api/reports/stats-categories", reportController);
    }
}
