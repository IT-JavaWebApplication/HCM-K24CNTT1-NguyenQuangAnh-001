package com.exam.controller;

import com.exam.model.Book;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/books")
public class BookController {
    private static List<Book> bookList = new ArrayList<>();
    private static Long currentId = 1L;

    @GetMapping
    public String listBooks(@RequestParam(value = "search", required = false) String search, Model model) {
        List<Book> displayList = bookList;
        if (search != null && ! search.isEmpty()) {
            String keyword = search.toLowerCase();
            displayList = bookList.stream().filter(b -> b.getTitle().toLowerCase().contains(keyword) || b.getAuthor().toLowerCase().contains(keyword)).collect(Collectors.toList());
        }
        model.addAttribute("books", displayList);
        return "book-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        return "book-form";
    }

    @PostMapping("/save")
    public String saveBook(@ModelAttribute("book") Book book, Model model, RedirectAttributes redirectAttributes) {
        boolean hasError = false;
        int currentYear = LocalDateTime.now().getYear();

        if (book.getTitle() == null || book.getTitle().length() < 5 || book.getTitle().length() > 200) {
            model.addAttribute("errTitle","Tieu de phai tu 5-200 ky tu");
            hasError = true;
        }
        if (book.getAuthor() == null || book.getAuthor().length() < 3 || book.getAuthor().length() > 100) {
            model.addAttribute("errAuthor", "tac gia phai tu 3-100 ky tu");
            hasError = true;
        }
        if (book.getGenre() == null || book.getGenre().isEmpty()) {
            model.addAttribute("errGenre", "Vui long chon the loai");
            hasError = true;
        }
        if (book.getYear() == null || book.getYear() < 1900 || book.getYear() > currentYear) {
            model.addAttribute("errYear", "Nam tu 1900 den" + currentYear);
            hasError = true;
        }

        if (book.getPages() == null || book.getPages() < 20 || book.getPages() > 2000) {
            model.addAttribute("errPages", "So trang phai tu 20-2000");
            hasError = true;
        }
        if(hasError) {
            return "book-form";
        }

        if (book.getId() == null) {
            book.setId(currentId++);
            bookList.add(book);
            redirectAttributes.addFlashAttribute("successMessage", "Da them sach thanh cong!");
        } else {
            for(int i = 0; i < bookList.size(); i++) {
                if (bookList.get(i).getId().equals(book.getId())){
                    bookList.set(i, book);
                    redirectAttributes.addFlashAttribute("successMessage", "Da cap nhat sach thanh cong!");
                    break;
                }
            }
        }
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book = bookList.stream() .filter(b -> b.getId().equals(id)).findFirst().orElse(null);
        model.addAttribute("book", book);
        return "book-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookList.removeIf(b -> b.getId().equals(id));
        return "redirect:/books";
    }

//    @GetMapping("/")
//    public String home() {
//        return "redirect:/books";
//    }

//    @GetMapping("/")
//    public String index() {
//        return "redirect:/books";
//    }
}
