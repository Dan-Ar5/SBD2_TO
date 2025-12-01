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
import com.library.books.controller.AuthorController;
import com.library.books.controller.BookController;
import com.library.books.controller.CategoryController;
import com.library.books.repository.author.AuthorRepository;
import com.library.books.repository.author.IAuthorRepository;
import com.library.books.repository.book.BookRepository;
import com.library.books.repository.book.IBookRepository;
import com.library.books.repository.category.CategoryRepository;
import com.library.books.repository.category.ICategoryRepository;
import com.library.books.service.AuthorService;
import com.library.books.service.BookService;
import com.library.books.service.CategoryService;
import com.library.common.config.Config;
import com.library.common.http.Router;
import com.library.common.storage.ImageService;
import com.library.users.controller.UserController;
import com.library.users.repository.IUserRepository;
import com.library.users.repository.UserRepository;
import com.library.users.service.UserService;
import com.sun.net.httpserver.HttpServer;
import com.library.loans.controller.LoanController;
import com.library.loans.service.LoanService;
import com.library.loans.repository.ILoanRepository;
import com.library.loans.repository.ISuspensionRepository;
import com.library.loans.repository.LoanRepository;
import com.library.loans.repository.SuspensionRepository;

public class App {
    public static void main(String[] args) {
        try {
            // Load configuration values
            String host = Config.get("server.host", "localhost");
            int port = Config.getInt("server.port", 8080);

            JwtTokenService jwtTokenService = new JwtTokenService();
            AuthMiddleware authMiddleware = new AuthMiddleware(jwtTokenService);
            ImageService imageService = new ImageService(Config.get("storage.rootUploadDir", "./uploads"));

            // Repositories for users
            IUserRepository userRepo = new UserRepository();
            IActivationTokenRepository activationRepo = new ActivationTokenRepository();
            IPasswordResetTokenRepository resetRepo = new PasswordResetTokenRepository();
            IRevokedTokenRepository revokedRepo = new RevokedTokenRepository();

            // Repositories for books
            ICategoryRepository categoryRepo = new CategoryRepository();
            IAuthorRepository authorRepo = new AuthorRepository();
            IBookRepository bookRepo = new BookRepository();

            AuthService authService = new AuthService(userRepo, activationRepo, resetRepo, revokedRepo, jwtTokenService, imageService);
            CategoryService categoryService = new CategoryService(categoryRepo);
            AuthorService authorService = new AuthorService(authorRepo);
            BookService bookService = new BookService(bookRepo, categoryRepo, authorRepo, imageService);
            UserService userService = new UserService(userRepo, resetRepo, jwtTokenService);

            AuthController authController = new AuthController(authService, authMiddleware);
            CategoryController categoryController = new CategoryController(categoryService, authMiddleware);
            AuthorController authorController = new AuthorController(authorService, authMiddleware);
            BookController bookController = new BookController(bookService, authMiddleware);
            UserController userController = new UserController(userService, authMiddleware);

            ISuspensionRepository suspensionRepo = new SuspensionRepository();
            ILoanRepository loanRepo = new LoanRepository();
            LoanService loanService = new LoanService(loanRepo, suspensionRepo);

            LoanController loanController = new LoanController(loanService, (SuspensionRepository) suspensionRepo, authMiddleware);

            // Create HTTP server
            HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);

            // Register routes
            Router.registerRoutes(server, authController, categoryController, authorController, bookController,userController, loanController);

            server.setExecutor(Executors.newFixedThreadPool(10));
            server.start();

            System.out.println("Starting server at http://" + host + ":" + port);
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}