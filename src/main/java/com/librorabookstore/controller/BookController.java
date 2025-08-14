package com.librorabookstore.controller;

import com.librorabookstore.model.Book;
import com.librorabookstore.service.BookService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
// @RequestMapping("/books")  // Temporarily disabled to fix API conflicts
public class BookController {

    @Autowired
    private BookService bookService;

    private static final List<String> CATEGORIES = Arrays.asList(
            "Fiction", "Mystery", "Science Fiction", "Fantasy", "Biography",
            "History", "Romance", "Thriller", "Self-Help", "Business",
            "Children", "Young Adult", "Poetry", "Drama", "Reference"
    );

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("loggedInAdmin") != null;
    }

    private Double parseDouble(String str) {
        return (str != null && !str.isEmpty()) ? Double.parseDouble(str) : null;
    }

    private Integer parseInt(String str) {
        return (str != null && !str.isEmpty()) ? Integer.parseInt(str) : null;
    }

    @GetMapping
    public String getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String minPrice,
            @RequestParam(required = false) String maxPrice,
            @RequestParam(required = false) String minStock,
            HttpSession session,
            Model model) {

        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        Page<Book> booksPage;

        keyword = keyword.trim();

        if (!keyword.isEmpty()) {
            booksPage = bookService.searchBooks(keyword, pageable);
            model.addAttribute("keyword", keyword);
        } else if (category != null || minPrice != null || maxPrice != null || minStock != null) {
            Double minPriceVal = parseDouble(minPrice);
            Double maxPriceVal = parseDouble(maxPrice);
            Integer minStockVal = parseInt(minStock);
            booksPage = bookService.getBooksByFilters(category, minPriceVal, maxPriceVal, minStockVal, pageable);

            model.addAttribute("categoryFilter", category);
            model.addAttribute("minPriceFilter", minPrice);
            model.addAttribute("maxPriceFilter", maxPrice);
            model.addAttribute("minStockFilter", minStock);
        } else {
            booksPage = bookService.getBooksPaginated(pageable);
        }

        model.addAttribute("books", booksPage.getContent());
        model.addAttribute("currentPage", booksPage.getNumber());
        model.addAttribute("totalPages", booksPage.getTotalPages());
        model.addAttribute("totalItems", booksPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("categories", CATEGORIES);

        return "book/list";
    }

    @GetMapping("/new")
    public String showAddBookForm(HttpSession session, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        model.addAttribute("book", new Book());
        model.addAttribute("categories", CATEGORIES);
        return "book/create";
    }

    @PostMapping("/new")
    public String addBook(@Valid @ModelAttribute("book") Book book,
                          BindingResult result,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "book/create";
        }
        bookService.saveBook(book);
        redirectAttributes.addFlashAttribute("successMessage", "Book added successfully!");
        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String showUpdateBookForm(@PathVariable Long id,
                                     HttpSession session,
                                     Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        Book book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("categories", CATEGORIES);
        return "book/update";
    }

    @PostMapping("/{id}/update")
    public String updateBook(@PathVariable Long id,
                             @Valid @ModelAttribute("book") Book bookDetails,
                             BindingResult result,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            model.addAttribute("categories", CATEGORIES);
            return "book/update";
        }
        bookService.updateBook(id, bookDetails);
        redirectAttributes.addFlashAttribute("successMessage", "Book updated successfully!");
        return "redirect:/books";
    }

    @PostMapping("/{id}/delete")
    public String deleteBook(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        // Get admin user information from session
        com.librorabookstore.model.User loggedInUser = (com.librorabookstore.model.User) session.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            bookService.deleteBook(id, loggedInUser.getId(), loggedInUser.getUsername());
        } else {
            // Fallback to the original method if no user context is available
            bookService.deleteBook(id);
        }

        redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully!");
        return "redirect:/books";
    }

    @GetMapping("/low-stock")
    public String getLowStockBooks(@RequestParam(defaultValue = "5") Integer threshold,
                                   HttpSession session,
                                   Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        List<Book> lowStockBooks = bookService.getLowStockBooks(threshold);
        model.addAttribute("books", lowStockBooks);
        model.addAttribute("threshold", threshold);
        model.addAttribute("lowStockView", true);
        model.addAttribute("categories", CATEGORIES);
        return "book/list";
    }
}
