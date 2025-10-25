package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 借阅记录实体
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书借阅记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("library_borrow_record")
public class BorrowRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户姓名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 图书ID
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * 书名
     */
    @TableField("book_title")
    private String bookTitle;

    /**
     * ISBN
     */
    @TableField("book_isbn")
    private String bookIsbn;

    /**
     * 借阅日期
     */
    @TableField("borrow_date")
    private LocalDate borrowDate;

    /**
     * 应还日期
     */
    @TableField("due_date")
    private LocalDate dueDate;

    /**
     * 实际归还日期
     */
    @TableField("return_date")
    private LocalDate returnDate;

    /**
     * 续借次数
     */
    @TableField("renew_count")
    private Integer renewCount;

    /**
     * 最大续借次数
     */
    @TableField("max_renew_count")
    private Integer maxRenewCount;

    /**
     * 状态（BORROWED-在借，RETURNED-已还，OVERDUE-逾期，LOST-丢失，DAMAGED-损坏）
     */
    @TableField("status")
    private String status;

    /**
     * 罚款金额
     */
    @TableField("fine_amount")
    private BigDecimal fineAmount;

    /**
     * 罚款是否已缴纳
     */
    @TableField("fine_paid")
    private Boolean finePaid;

    /**
     * 操作员ID（借书时）
     */
    @TableField("borrow_operator_id")
    private Long borrowOperatorId;

    /**
     * 操作员ID（还书时）
     */
    @TableField("return_operator_id")
    private Long returnOperatorId;

    /**
     * 借书地点
     */
    @TableField("borrow_location")
    private String borrowLocation;

    /**
     * 还书地点
     */
    @TableField("return_location")
    private String returnLocation;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 评分（1-5分，还书后可评）
     */
    @TableField("rating")
    private Integer rating;

    /**
     * 评价内容
     */
    @TableField("review")
    private String review;

    /**
     * 是否已发送逾期提醒
     */
    @TableField("overdue_reminded")
    private Boolean overdueReminded;

    /**
     * 是否已发送到期提醒
     */
    @TableField("due_reminded")
    private Boolean dueReminded;

    /**
     * 乐观锁版本
     */
    @Version
    @TableField("version")
    private Integer version;
}
