package com.smartcampus.library.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.library.dto.BookCreateDTO;
import com.smartcampus.library.dto.BookQueryDTO;
import com.smartcampus.library.dto.BookUpdateDTO;
import com.smartcampus.library.vo.BookStatisticsVO;
import com.smartcampus.library.vo.BookVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 图书服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书管理核心业务接口
 */
public interface BookService {

    /**
     * 添加图书
     *
     * @param createDTO 图书创建信息
     * @return 图书ID
     */
    Long addBook(BookCreateDTO createDTO);

    /**
     * 通过ISBN添加图书
     *
     * @param isbn ISBN编号
     * @param count 数量
     * @return 图书ID
     */
    Long addBookByISBN(String isbn, Integer count);

    /**
     * 批量导入图书
     *
     * @param file Excel文件
     * @return 导入结果
     */
    Map<String, Object> batchImport(MultipartFile file);

    /**
     * 更新图书信息
     *
     * @param id 图书ID
     * @param updateDTO 更新信息
     */
    void updateBook(Long id, BookUpdateDTO updateDTO);

    /**
     * 删除图书
     *
     * @param id 图书ID
     */
    void deleteBook(Long id);

    /**
     * 根据ID获取图书
     *
     * @param id 图书ID
     * @return 图书信息
     */
    BookVO getBookById(Long id);

    /**
     * 搜索图书
     *
     * @param keyword 关键词
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 搜索结果
     */
    Page<BookVO> searchBooks(String keyword, Integer pageNum, Integer pageSize);

    /**
     * 按分类浏览
     *
     * @param categoryId 分类ID
     * @param limit 限制数量
     * @return 分类图书列表
     */
    Map<String, List<BookVO>> browseByCategory(Long categoryId, Integer limit);

    /**
     * 获取库存信息
     *
     * @param id 图书ID
     * @return 库存信息
     */
    Map<String, Object> getStock(Long id);

    /**
     * 获取图书位置
     *
     * @param id 图书ID
     * @return 书架位置
     */
    String getLocation(Long id);

    /**
     * 获取新书列表
     *
     * @param days 天数
     * @param limit 限制数量
     * @return 新书列表
     */
    List<BookVO> getNewBooks(Integer days, Integer limit);

    /**
     * 获取统计信息
     *
     * @return 统计信息
     */
    BookStatisticsVO getStatistics();

    /**
     * 分页查询图书
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<BookVO> pageBooks(BookQueryDTO queryDTO);

    /**
     * 更新借阅次数
     *
     * @param bookId 图书ID
     */
    void incrementBorrowCount(Long bookId);

    /**
     * 更新浏览次数
     *
     * @param bookId 图书ID
     */
    void incrementViewCount(Long bookId);

    /**
     * 检查图书是否可借
     *
     * @param bookId 图书ID
     * @return 是否可借
     */
    boolean checkAvailable(Long bookId);
}