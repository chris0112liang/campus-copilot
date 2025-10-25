package com.smartcampus.library.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.library.dto.BookCreateDTO;
import com.smartcampus.library.dto.BookQueryDTO;
import com.smartcampus.library.dto.BookUpdateDTO;
import com.smartcampus.library.service.BookService;
import com.smartcampus.library.vo.BookStatisticsVO;
import com.smartcampus.library.vo.BookVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 图书管理控制器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供图书的入库、查询、借阅、检索等API接口
 */
@RestController
@RequestMapping("/api/books")
@Tag(name = "图书管理", description = "图书入库、查询、借阅、检索等接口")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * 添加图书（新书入库）
     */
    @PostMapping
    @Operation(summary = "新书入库", description = "添加新图书到系统")
    @PreAuthorize("hasAuthority('library:book:add')")
    public ApiResult<Long> addBook(@Validated @RequestBody BookCreateDTO createDTO) {
        Long bookId = bookService.addBook(createDTO);
        return ApiResult.success(bookId);
    }

    /**
     * ISBN自动录入
     */
    @PostMapping("/isbn/{isbn}")
    @Operation(summary = "ISBN自动录入", description = "通过ISBN自动获取图书信息并录入")
    @PreAuthorize("hasAuthority('library:book:add')")
    public ApiResult<Long> addBookByISBN(@PathVariable String isbn,
                                         @RequestParam(defaultValue = "1") Integer count) {
        Long bookId = bookService.addBookByISBN(isbn, count);
        return ApiResult.success(bookId);
    }

    /**
     * 批量入库
     */
    @PostMapping("/batch")
    @Operation(summary = "批量入库", description = "通过Excel批量导入图书")
    @PreAuthorize("hasAuthority('library:book:batch')")
    public ApiResult<Map<String, Object>> batchImport(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = bookService.batchImport(file);
        return ApiResult.success(result);
    }

    /**
     * 更新图书信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新图书信息")
    @PreAuthorize("hasAuthority('library:book:update')")
    public ApiResult<Void> updateBook(@PathVariable Long id,
                                      @Validated @RequestBody BookUpdateDTO updateDTO) {
        bookService.updateBook(id, updateDTO);
        return ApiResult.success();
    }

    /**
     * 删除图书（下架）
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "下架图书", description = "将图书下架，不再提供借阅")
    @PreAuthorize("hasAuthority('library:book:delete')")
    public ApiResult<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ApiResult.success();
    }

    /**
     * 获取图书详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查看图书详情")
    @PreAuthorize("hasAuthority('library:book:query')")
    public ApiResult<BookVO> getBookById(@PathVariable Long id) {
        BookVO book = bookService.getBookById(id);
        return ApiResult.success(book);
    }

    /**
     * 图书搜索（全文搜索）
     */
    @GetMapping("/search")
    @Operation(summary = "全文搜索", description = "基于Elasticsearch的全文搜索")
    public ApiResult<Page<BookVO>> searchBooks(@RequestParam String keyword,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<BookVO> books = bookService.searchBooks(keyword, pageNum, pageSize);
        return ApiResult.success(books);
    }

    /**
     * 分类浏览
     */
    @GetMapping("/categories")
    @Operation(summary = "分类浏览", description = "按分类浏览图书")
    public ApiResult<Map<String, List<BookVO>>> browseByCategory(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, List<BookVO>> categoryBooks = bookService.browseByCategory(categoryId, limit);
        return ApiResult.success(categoryBooks);
    }

    /**
     * 库存查询
     */
    @GetMapping("/{id}/stock")
    @Operation(summary = "库存状态", description = "查询图书的库存状态")
    public ApiResult<Map<String, Object>> getStock(@PathVariable Long id) {
        Map<String, Object> stock = bookService.getStock(id);
        return ApiResult.success(stock);
    }

    /**
     * 位置查询
     */
    @GetMapping("/{id}/location")
    @Operation(summary = "书架位置", description = "查询图书的书架位置")
    public ApiResult<String> getLocation(@PathVariable Long id) {
        String location = bookService.getLocation(id);
        return ApiResult.success(location);
    }

    /**
     * 新书推荐
     */
    @GetMapping("/new")
    @Operation(summary = "新书上架", description = "获取最新上架的图书")
    public ApiResult<List<BookVO>> getNewBooks(@RequestParam(defaultValue = "30") Integer days,
                                               @RequestParam(defaultValue = "10") Integer limit) {
        List<BookVO> newBooks = bookService.getNewBooks(days, limit);
        return ApiResult.success(newBooks);
    }

    /**
     * 图书统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "馆藏统计", description = "获取图书馆的馆藏统计数据")
    @PreAuthorize("hasAuthority('library:book:statistics')")
    public ApiResult<BookStatisticsVO> getStatistics() {
        BookStatisticsVO statistics = bookService.getStatistics();
        return ApiResult.success(statistics);
    }

    /**
     * 分页查询图书
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询图书")
    @PreAuthorize("hasAuthority('library:book:list')")
    public ApiResult<Page<BookVO>> pageBooks(BookQueryDTO queryDTO) {
        Page<BookVO> page = bookService.pageBooks(queryDTO);
        return ApiResult.success(page);
    }
}