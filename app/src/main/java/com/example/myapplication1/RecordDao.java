package com.example.myapplication1;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * 历史记录数据库操作接口（Room自动生成实现类）
 */
@Dao
public interface RecordDao {
    /**
     * 插入一条运算记录
     */
    @Insert
    void insertRecord(CalculationRecord record);

    /**
     * 查询所有历史记录（按运算时间倒序，最新的在最前面）
     */
    @Query("SELECT * FROM calculation_records ORDER BY createTime DESC")
    List<CalculationRecord> getAllRecords();

    /**
     * 清空所有历史记录
     */
    @Query("DELETE FROM calculation_records")
    void deleteAllRecords();
}
