
package kz.iitu.springlab.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import kz.iitu.springlab.catalog.Author;
import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookService;
import kz.iitu.springlab.catalog.Genre;

@Controller
@RequestMapping("/books")
public class BookPageController {

    private final BookService service;

    public BookPageController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String author,
            Model model) {

        model.addAttribute("books", service.findAll(author));
        model.addAttribute("author", author);
        model.addAttribute("title", "Catalogue");

        return "books/list";
    }
    @GetMapping("/new")
    public String newBook() {
        return "books/new";
    }
    
    @PostMapping
    public String create(
            @RequestParam String title,
            @RequestParam String author,
            @RequestParam int year,
            RedirectAttributes redirect) {

        Book book = new Book(
                title.trim(),
                Genre.OTHER,
                year
        );

        book.setAuthor(new Author(author.trim(), null));

        Book saved = service.create(book);

        redirect.addFlashAttribute(
                "message",
                "Book \"" + saved.getTitle() + "\" has been added"
        );

        return "redirect:/books";
    }
}
