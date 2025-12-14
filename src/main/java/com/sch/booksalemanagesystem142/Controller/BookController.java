package com.sch.booksalemanagesystem142.Controller;

import com.sch.booksalemanagesystem142.Bean.Book;
import com.sch.booksalemanagesystem142.Service.BookService;
import com.sch.booksalemanagesystem142.Utils.ApiResponse;
import com.sch.booksalemanagesystem142.Utils.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BookController - 图书管理控制器
 *
 * 工业级规范：
 *  - 控制器只负责接收参数与返回响应（IO 层）
 *  - 业务逻辑全部在 BookService 中实现（如分类、出版社有效性校验）
 *  - 使用统一响应模型 ApiResponse
 *  - 参数校验使用 Preconditions
 *  - 所有业务异常交由全局异常处理器处理
 */
@RestController
@RequestMapping("/api/book")
public class BookController {

    private static final Logger log = LoggerFactory.getLogger(BookController.class);

    @Autowired
    private BookService bookService;

    /**
     * 查询所有图书列表
     */
    @GetMapping("/list")
    public ApiResponse<List<Book>> listAll() {
        List<Book> books = bookService.findAll();
        return ApiResponse.success(books);
    }

    /**
     * 根据 ID 查询图书
     */
    @GetMapping("/{id}")
    public ApiResponse<Book> getById(@PathVariable("id") Integer id) {
        Preconditions.checkNotNull(id, "图书 ID 不能为空");

        Book book = bookService.findById(id);
        return ApiResponse.success(book);
    }

    /**
     * 创建图书
     */
    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody Book book) {

        Preconditions.checkNotNull(book, "图书对象不能为空");
        Preconditions.checkNotBlank(book.getBookName(), "图书名称不能为空");
        Preconditions.checkNotNull(book.getCategoryId(), "分类 ID 不能为空");
        Preconditions.checkNotNull(book.getPublisherId(), "出版社 ID 不能为空");

        // 所有校验与创建逻辑在 Service 中处理
        bookService.insertBook(book);

        log.info("[BookController] 创建图书 bookName={}, categoryId={}, publisherId={}",
                book.getBookName(), book.getCategoryId(), book.getPublisherId());

        return ApiResponse.success();
    }

    /**
     * 更新图书
     */
    @PutMapping("/update")
    public ApiResponse<Void> update(@RequestBody Book book) {

        Preconditions.checkNotNull(book, "图书对象不能为空");
        Preconditions.checkNotNull(book.getBookId(), "图书 ID 不能为空");
        Preconditions.checkNotBlank(book.getBookName(), "图书名称不能为空");
        Preconditions.checkNotNull(book.getCategoryId(), "分类 ID 不能为空");
        Preconditions.checkNotNull(book.getPublisherId(), "出版社 ID 不能为空");

        bookService.updateBook(book);

        log.info("[BookController] 更新图书 id={}, name={}, categoryId={}, publisherId={}",
                book.getBookId(), book.getBookName(), book.getCategoryId(), book.getPublisherId());

        return ApiResponse.success();
    }

    /**
     * 删除图书
     *
     *  - Service 层应校验该图书是否有库存、是否出现在销售/进货明细中
     *  - 若有引用，拒绝删除（避免数据不一致）
     */
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {

        Preconditions.checkNotNull(id, "图书 ID 不能为空");

        bookService.deleteBook(id);

        log.info("[BookController] 删除图书 id={}", id);

        return ApiResponse.success();
    }
}
