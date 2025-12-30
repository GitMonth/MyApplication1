package com.example.myapplication1;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * 历史计算记录实体类，对应数据库表 calculation_records
 */
@Entity(tableName = "calculation_records")
public class CalculationRecord {
    // 主键，自增（唯一标识每条记录）
    @PrimaryKey(autoGenerate = true)
    private long id;
    // 运算表达式（如 "1+2=3"、"5×6-2=28"）
    private String expression;
    // 运算时间（毫秒级时间戳，用于排序）
    private long createTime;

    // 构造函数（不含id，因为id自增）
    public CalculationRecord(String expression, long createTime) {
        this.expression = expression;
        this.createTime = createTime;
    }

    // Getter & Setter 方法（Room需要通过这些方法访问字段）
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}