package com.librorabookstore.config;

import com.librorabookstore.model.*;
import com.librorabookstore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class SampleDataLoader implements CommandLineRunner {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only load sample data if no books exist
        if (bookRepository.count() == 0) {
            loadSampleData();
        }
    }

    private void loadSampleData() {
        System.out.println("Loading sample data...");

        // Create sample books
        List<Book> books = Arrays.asList(
            new Book("The Great Gatsby", "F. Scott Fitzgerald", "9780743273565",
                    new BigDecimal("12.99"), 50, "Fiction",
                    "A classic American novel set in the Jazz Age", "Scribner"),
            new Book("To Kill a Mockingbird", "Harper Lee", "9780061120084",
                    new BigDecimal("14.99"), 30, "Fiction",
                    "A gripping tale of racial injustice and childhood innocence", "J.B. Lippincott & Co."),
            new Book("1984", "George Orwell", "9780451524935",
                    new BigDecimal("13.99"), 25, "Fiction",
                    "A dystopian social science fiction novel", "Secker & Warburg"),
            new Book("Pride and Prejudice", "Jane Austen", "9780141439518",
                    new BigDecimal("11.99"), 40, "Romance",
                    "A romantic novel of manners", "T. Egerton, Whitehall"),
            new Book("The Catcher in the Rye", "J.D. Salinger", "9780316769174",
                    new BigDecimal("15.99"), 20, "Fiction",
                    "A coming-of-age story", "Little, Brown and Company"),
            new Book("Harry Potter and the Philosopher's Stone", "J.K. Rowling", "9780747532699",
                    new BigDecimal("16.99"), 100, "Fantasy",
                    "The first book in the Harry Potter series", "Bloomsbury"),
            new Book("The Lord of the Rings", "J.R.R. Tolkien", "9780544003415",
                    new BigDecimal("24.99"), 35, "Fantasy",
                    "An epic high-fantasy novel", "Allen & Unwin"),
            new Book("The Hobbit", "J.R.R. Tolkien", "9780547928227",
                    new BigDecimal("18.99"), 45, "Fantasy",
                    "A fantasy novel and children's book", "Allen & Unwin"),
            new Book("Dune", "Frank Herbert", "9780441013593",
                    new BigDecimal("19.99"), 30, "Science Fiction",
                    "An epic science fiction novel", "Chilton Books"),
            new Book("The Chronicles of Narnia", "C.S. Lewis", "9780064471190",
                    new BigDecimal("22.99"), 25, "Fantasy",
                    "A series of fantasy novels", "Geoffrey Bles")
        );

        bookRepository.saveAll(books);
        System.out.println("Created " + books.size() + " sample books");

        // Create sample customers
        List<Customer> customers = Arrays.asList(
            new Customer("John Smith", "john.smith@email.com", "password123",
                        "123 Main Street, New York, NY 10001", "+1234567890"),
            new Customer("Sarah Johnson", "sarah.johnson@email.com", "password123",
                        "456 Oak Avenue, Los Angeles, CA 90210", "+1234567891"),
            new Customer("Michael Brown", "michael.brown@email.com", "password123",
                        "789 Pine Road, Chicago, IL 60601", "+1234567892"),
            new Customer("Emily Davis", "emily.davis@email.com", "password123",
                        "321 Elm Street, Houston, TX 77001", "+1234567893"),
            new Customer("David Wilson", "david.wilson@email.com", "password123",
                        "654 Maple Drive, Phoenix, AZ 85001", "+1234567894")
        );

        customerRepository.saveAll(customers);
        System.out.println("Created " + customers.size() + " sample customers");

        // Create sample orders
        createSampleOrders(books, customers);

        System.out.println("Sample data loading completed!");
    }

    private void createSampleOrders(List<Book> books, List<Customer> customers) {
        // Order 1: John Smith - Delivered, Paid
        Order order1 = new Order(customers.get(0).getId(), customers.get(0).getName(),
                                new BigDecimal("27.98"), customers.get(0).getAddress());
        order1.setStatus(Order.Status.DELIVERED);
        order1.setPaymentStatus(Order.PaymentStatus.PAID);
        order1.setOrderDate(LocalDateTime.now().minusDays(10));
        orderRepository.save(order1);

        OrderItem item1_1 = new OrderItem(books.get(0), 1, books.get(0).getPrice());
        item1_1.setOrder(order1);
        orderItemRepository.save(item1_1);

        OrderItem item1_2 = new OrderItem(books.get(1), 1, books.get(1).getPrice());
        item1_2.setOrder(order1);
        orderItemRepository.save(item1_2);

        // Order 2: John Smith - Processing, Paid
        Order order2 = new Order(customers.get(0).getId(), customers.get(0).getName(),
                                new BigDecimal("41.97"), customers.get(0).getAddress());
        order2.setStatus(Order.Status.PROCESSING);
        order2.setPaymentStatus(Order.PaymentStatus.PAID);
        order2.setOrderDate(LocalDateTime.now().minusDays(5));
        orderRepository.save(order2);

        OrderItem item2_1 = new OrderItem(books.get(2), 1, books.get(2).getPrice());
        item2_1.setOrder(order2);
        orderItemRepository.save(item2_1);

        OrderItem item2_2 = new OrderItem(books.get(3), 1, books.get(3).getPrice());
        item2_2.setOrder(order2);
        orderItemRepository.save(item2_2);

        OrderItem item2_3 = new OrderItem(books.get(4), 1, books.get(4).getPrice());
        item2_3.setOrder(order2);
        orderItemRepository.save(item2_3);

        // Order 3: Sarah Johnson - Ready, Paid
        Order order3 = new Order(customers.get(1).getId(), customers.get(1).getName(),
                                new BigDecimal("35.98"), customers.get(1).getAddress());
        order3.setStatus(Order.Status.READY);
        order3.setPaymentStatus(Order.PaymentStatus.PAID);
        order3.setOrderDate(LocalDateTime.now().minusDays(3));
        orderRepository.save(order3);

        OrderItem item3_1 = new OrderItem(books.get(5), 1, books.get(5).getPrice());
        item3_1.setOrder(order3);
        orderItemRepository.save(item3_1);

        OrderItem item3_2 = new OrderItem(books.get(7), 1, books.get(7).getPrice());
        item3_2.setOrder(order3);
        orderItemRepository.save(item3_2);

        // Order 4: Sarah Johnson - Placed, Pending
        Order order4 = new Order(customers.get(1).getId(), customers.get(1).getName(),
                                new BigDecimal("19.99"), customers.get(1).getAddress());
        order4.setStatus(Order.Status.PLACED);
        order4.setPaymentStatus(Order.PaymentStatus.PENDING);
        order4.setOrderDate(LocalDateTime.now().minusDays(1));
        orderRepository.save(order4);

        OrderItem item4_1 = new OrderItem(books.get(8), 1, books.get(8).getPrice());
        item4_1.setOrder(order4);
        orderItemRepository.save(item4_1);

        // Order 5: Michael Brown - Delivered, Paid
        Order order5 = new Order(customers.get(2).getId(), customers.get(2).getName(),
                                new BigDecimal("47.98"), customers.get(2).getAddress());
        order5.setStatus(Order.Status.DELIVERED);
        order5.setPaymentStatus(Order.PaymentStatus.PAID);
        order5.setOrderDate(LocalDateTime.now().minusDays(7));
        orderRepository.save(order5);

        OrderItem item5_1 = new OrderItem(books.get(6), 1, books.get(6).getPrice());
        item5_1.setOrder(order5);
        orderItemRepository.save(item5_1);

        OrderItem item5_2 = new OrderItem(books.get(9), 1, books.get(9).getPrice());
        item5_2.setOrder(order5);
        orderItemRepository.save(item5_2);

        // Order 6: Michael Brown - Cancelled, Refunded
        Order order6 = new Order(customers.get(2).getId(), customers.get(2).getName(),
                                new BigDecimal("15.99"), customers.get(2).getAddress());
        order6.setStatus(Order.Status.CANCELLED);
        order6.setPaymentStatus(Order.PaymentStatus.REFUNDED);
        order6.setOrderDate(LocalDateTime.now().minusDays(2));
        orderRepository.save(order6);

        OrderItem item6_1 = new OrderItem(books.get(4), 1, books.get(4).getPrice());
        item6_1.setOrder(order6);
        orderItemRepository.save(item6_1);

        // Order 7: Emily Davis - Processing, Paid
        Order order7 = new Order(customers.get(3).getId(), customers.get(3).getName(),
                                new BigDecimal("38.97"), customers.get(3).getAddress());
        order7.setStatus(Order.Status.PROCESSING);
        order7.setPaymentStatus(Order.PaymentStatus.PAID);
        order7.setOrderDate(LocalDateTime.now().minusDays(4));
        orderRepository.save(order7);

        OrderItem item7_1 = new OrderItem(books.get(0), 1, books.get(0).getPrice());
        item7_1.setOrder(order7);
        orderItemRepository.save(item7_1);

        OrderItem item7_2 = new OrderItem(books.get(2), 1, books.get(2).getPrice());
        item7_2.setOrder(order7);
        orderItemRepository.save(item7_2);

        OrderItem item7_3 = new OrderItem(books.get(3), 1, books.get(3).getPrice());
        item7_3.setOrder(order7);
        orderItemRepository.save(item7_3);

        // Order 8: David Wilson - Placed, Pending
        Order order8 = new Order(customers.get(4).getId(), customers.get(4).getName(),
                                new BigDecimal("24.99"), customers.get(4).getAddress());
        order8.setStatus(Order.Status.PLACED);
        order8.setPaymentStatus(Order.PaymentStatus.PENDING);
        order8.setOrderDate(LocalDateTime.now().minusHours(6));
        orderRepository.save(order8);

        OrderItem item8_1 = new OrderItem(books.get(6), 1, books.get(6).getPrice());
        item8_1.setOrder(order8);
        orderItemRepository.save(item8_1);

        System.out.println("Created 8 sample orders with order items");
    }
}
