package com.example.myapplication1;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

/**
 * Room数据库单例类，全局唯一
 */
@Database(entities = {CalculationRecord.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    // 单例实例（volatile保证多线程可见性）
    private static volatile AppDatabase INSTANCE;

    // 获取DAO对象（Room自动实现）
    public abstract RecordDao recordDao();

    /**
     * 获取数据库单例
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) { // 双重校验锁，避免多线程创建多个实例
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(), // 全局上下文，避免内存泄漏
                            AppDatabase.class,
                            "calculator_records_db" // 数据库文件名
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}