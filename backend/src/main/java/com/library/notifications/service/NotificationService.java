package com.library.notifications.service;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.library.notifications.dto.CreateNotificationRequest;
import com.library.notifications.dto.FilterNotificationRequest;
import com.library.notifications.dto.NotificationResponse;
import com.library.notifications.model.Notification;
import com.library.notifications.repository.NotificationRepository;
import com.library.books.model.Book;
import com.library.books.repository.category.CategoryRepository;
// TODO: Implementar cuando esté disponible el módulo de loans
// import com.library.loans.model.Loan;
// import com.library.loans.repository.LoanRepository;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;
//import com.library.common.email.EmailService;

public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final CategoryRepository categoryRepository;
    // TODO: Descomentar cuando esté disponible el módulo de loans
    // private final LoanRepository loanRepository = new LoanRepository();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public NotificationService(NotificationRepository notificationRepository, CategoryRepository categoryRepository) {
        this.notificationRepository = notificationRepository;
        this.categoryRepository = categoryRepository;
        // Inicializar el scheduler para recordatorios automáticos
        startDailyReminderChecker();
    }

    // Crear una nueva notificación
    public void createNotification(CreateNotificationRequest request) {
        Notification notification = new Notification(
            request.userId,
            request.type,
            request.title,
            request.message
        );

        // Guardar en base de datos
        notificationRepository.save(notification);

        // Enviar email si está habilitado y hay usuario
        if (request.sendEmail && request.userId != null) {
            sendNotificationEmail(notification);
        }
    }

    // Obtener notificaciones del usuario
    public List<NotificationResponse> getUserNotifications(long userId) {
        List<Notification> notifications = notificationRepository.findByUserId(userId);
        return notifications.stream().map(this::mapToResponse).toList();
    }

    // Obtener notificaciones no leídas del usuario
    public List<NotificationResponse> getUnreadNotifications(long userId) {
        List<Notification> notifications = notificationRepository.findUnreadByUserId(userId);
        return notifications.stream().map(this::mapToResponse).toList();
    }

    // Obtener notificaciones generales
    public List<NotificationResponse> getGeneralNotifications() {
        List<Notification> notifications = notificationRepository.findGeneralNotifications();
        return notifications.stream().map(this::mapToResponse).toList();
    }

    // Marcar notificación como leída
    public void markAsRead(long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    // Marcar todas las notificaciones como leídas para un usuario
    public void markAllAsReadForUser(long userId) {
        notificationRepository.markAllAsReadForUser(userId);
    }

    // Contar notificaciones no leídas
    public long getUnreadCount(long userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    // Filtrar notificaciones
    public List<NotificationResponse> filterNotifications(FilterNotificationRequest request) {
        List<Notification> notifications = notificationRepository.filter(
            request.userId,
            request.type,
            request.isRead
        );
        return notifications.stream().map(this::mapToResponse).toList();
    }

    // Obtener todas las notificaciones con paginación
    public PaginatedResponse<NotificationResponse> getAllNotifications(PaginationRequest paginationRequest) {
        List<Notification> notifications = notificationRepository.findAll(
            paginationRequest.getOffset(),
            paginationRequest.size,
            paginationRequest.sortBy,
            paginationRequest.sortDir
        );

        List<NotificationResponse> notificationResponses = notifications.stream()
            .map(this::mapToResponse)
            .toList();

        long totalElements = notificationRepository.countAll();

        return new PaginatedResponse<>(
            notificationResponses,
            paginationRequest.page,
            paginationRequest.size,
            totalElements,
            paginationRequest.sortBy,
            paginationRequest.sortDir
        );
    }

    // Eliminar notificación
    public void deleteNotification(long notificationId) {
        notificationRepository.delete(notificationId);
    }

    // Crear recordatorio de devolución
    public void createReturnReminder(long userId, String userEmail, String bookTitle, String dueDate) {
        String title = "Recordatorio de Devolución";
        String message = String.format(
            "Te recordamos que debes devolver el libro '%s' antes del %s. " +
            "Por favor, acércate a la biblioteca para realizar la devolución.",
            bookTitle, dueDate
        );

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.userId = userId;
        request.type = "devolucion";
        request.title = title;
        request.message = message;
        request.sendEmail = true;

        createNotification(request);
    }

    // Crear notificación de libro vencido
    public void createOverdueNotification(long userId, String userEmail, String bookTitle, String dueDate) {
        String title = "Libro Vencido";
        String message = String.format(
            "El libro '%s' que tienes prestado venció el %s. " +
            "Por favor, devuélvelo lo antes posible para evitar sanciones.",
            bookTitle, dueDate
        );

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.userId = userId;
        request.type = "devolucion";
        request.title = title;
        request.message = message;
        request.sendEmail = true;

        createNotification(request);
    }

    //Notificar nuevo libro agregado a usuarios activos (llamado automáticamente por BookService)
    public void notifyNewBookAdded(Book book) {
        String categoryName = categoryRepository.findById(book.getCategoryId()).getName();
        String title = "Nuevo Libro Disponible";
        String message = String.format(
            "¡Tenemos un nuevo libro en nuestra colección! '%s' está ahora disponible en la categoría %s. " +
            "Visita la biblioteca para conocer más detalles y realizar tu préstamo.",
            book.getTitle(), categoryName
        );

        // Crear notificación general (sin user_id específico) para que todos puedan verla
        CreateNotificationRequest generalRequest = new CreateNotificationRequest();
        generalRequest.userId = null; // Notificación general
        generalRequest.type = "nuevo_libro";
        generalRequest.title = title;
        generalRequest.message = message;
        generalRequest.sendEmail = false; // No enviar email para notificación general

        createNotification(generalRequest);

        System.out.println("Notificación automática de nuevo libro creada: " + book.getTitle());
    }

    

    // Enviar notificación por email
    private void sendNotificationEmail(Notification notification) {
        if (notification.getUserId() == null) return;

        try {
            // TODO: Implementar cuando esté disponible el módulo de loans y users
            // Buscar el email del usuario a través del loan (si existe) o UserRepository
            /*
            List<Loan> userLoans = loanRepository.findActiveLoansByUser(notification.getUserId());
            String userEmail = null;
            
            if (!userLoans.isEmpty()) {
                userEmail = userLoans.get(0).getUserEmail();
            }
            
            if (userEmail != null) {
                String subject = "Notificación: " + notification.getTitle();
                String htmlContent = String.format(
                    "<h3>%s</h3><p>%s</p><hr><p><small>Este es un mensaje automático de la biblioteca.</small></p>",
                    notification.getTitle(),
                    notification.getMessage()
                );

                // Enviar email de forma asíncrona
                EmailService.sendEmailAsync(userEmail, subject, htmlContent);
            }
            */
            
            System.out.println("Email notification would be sent for user: " + notification.getUserId());
            
        } catch (Exception e) {
            System.err.println("Error enviando email de notificación: " + e.getMessage());
        }
    }

    // Tarea programada para revisar préstamos próximos a vencer
    private void startDailyReminderChecker() {
        // Ejecutar cada 24 horas, comenzando en 1 hora
        scheduler.scheduleAtFixedRate(this::checkDueLoans, 1, 24, TimeUnit.HOURS);
    }

    // Revisar préstamos que vencen en 3 días y crear recordatorios
    private void checkDueLoans() {
        try {
            System.out.println("Verificando préstamos próximos a vencer...");
            
            // TODO: Descomentar cuando esté disponible el módulo de loans
            /*
            // Buscar préstamos que vencen en 3 días
            List<Loan> dueIn3Days = loanRepository.findLoansWithDueDateInDays(3);
            
            for (Loan loan : dueIn3Days) {
                // Verificar si ya existe notificación de recordatorio para este préstamo
                // Para simplificar, solo crear si no hay notificaciones recientes del mismo tipo
                if (!hasRecentReminderNotification(loan.getUserId(), loan.getBookTitle())) {
                    createReturnReminder(
                        loan.getUserId(),
                        loan.getUserEmail(),
                        loan.getBookTitle(),
                        loan.getDueDate().substring(0, 10) // Solo fecha sin hora
                    );
                    
                    System.out.println("Recordatorio creado para usuario " + loan.getUserId() + 
                                     " - Libro: " + loan.getBookTitle());
                }
            }
            
            // También revisar préstamos vencidos
            List<Loan> overdueLoans = loanRepository.findOverdueLoans();
            
            for (Loan loan : overdueLoans) {
                // Crear notificación de vencimiento si no existe una reciente
                if (!hasRecentOverdueNotification(loan.getUserId(), loan.getBookTitle())) {
                    createOverdueNotification(
                        loan.getUserId(),
                        loan.getUserEmail(),
                        loan.getBookTitle(),
                        loan.getDueDate().substring(0, 10)
                    );
                    
                    System.out.println("Notificación de vencimiento creada para usuario " + loan.getUserId() + 
                                     " - Libro: " + loan.getBookTitle());
                }
            }
            */
            
            System.out.println("Checking completed - Loans module not yet implemented");
            
        } catch (Exception e) {
            System.err.println("Error en verificación de préstamos: " + e.getMessage());
        }
    }
/* 
    // Verificar si ya existe una notificación de recordatorio reciente para este usuario y libro
    private boolean hasRecentReminderNotification(long userId, String bookTitle) {
        // Buscar notificaciones de tipo "devolucion" para el usuario en los últimos 2 días
        // que contengan el título del libro en el mensaje
        FilterNotificationRequest filter = new FilterNotificationRequest();
        filter.userId = userId;
        filter.type = "devolucion";
        
        List<Notification> recentNotifications = notificationRepository.filter(
            filter.userId, filter.type, null
        );
        
        // Verificar si alguna contiene el título del libro y es reciente
        return recentNotifications.stream()
            .anyMatch(n -> n.getMessage().contains(bookTitle) && n.getTitle().contains("Recordatorio"));
    }

    // Verificar si ya existe una notificación de vencimiento reciente
    private boolean hasRecentOverdueNotification(long userId, String bookTitle) {
        FilterNotificationRequest filter = new FilterNotificationRequest();
        filter.userId = userId;
        filter.type = "devolucion";
        
        List<Notification> recentNotifications = notificationRepository.filter(
            filter.userId, filter.type, null
        );
        
        return recentNotifications.stream()
            .anyMatch(n -> n.getMessage().contains(bookTitle) && n.getTitle().contains("Vencido"));
    }
*/
    // Método helper para mapear entidad a DTO
    private NotificationResponse mapToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.notificationId = notification.getNotificationId();
        response.userId = notification.getUserId();
        response.type = notification.getType();
        response.title = notification.getTitle();
        response.message = notification.getMessage();
        response.isRead = notification.isRead();
        response.sentAt = notification.getSentAt();
        return response;
    }

    // Método para detener el scheduler (útil para testing o shutdown)
    public void shutdown() {
        scheduler.shutdown();
    }
}