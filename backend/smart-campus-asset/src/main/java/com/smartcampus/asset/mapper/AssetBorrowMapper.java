package com.smartcampus.asset.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.asset.entity.AssetBorrow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 资产借用Mapper
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Mapper
public interface AssetBorrowMapper extends BaseMapper<AssetBorrow> {
    
    /**
     * 查询逾期借用记录
     *
     * @return 逾期借用列表
     */
    @Select("SELECT * FROM asset_borrow WHERE status = 'BORROWED' AND expected_return_date < CURRENT_DATE")
    List<AssetBorrow> selectOverdueRecords();
    
    /**
     * 按借用人统计
     *
     * @param borrowerId 借用人ID
     * @return 借用次数
     */
    @Select("SELECT COUNT(*) FROM asset_borrow WHERE borrower_id = #{borrowerId}")
    Long countByBorrower(Long borrowerId);
}
