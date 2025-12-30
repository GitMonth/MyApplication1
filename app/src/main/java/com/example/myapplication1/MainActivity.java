package com.example.myapplication1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import com.example.myapplication1.databinding.ActivityMainBinding;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    // 原有计算器变量
    private ActivityMainBinding binding;
    private String currentNumber = "";
    private double previousResult = 0.0;
    private String currentOperator = "";
    private boolean isCalculated = false;

    // 新增历史记录相关变量
    private AppDatabase db;
    private ExecutorService executorService; // 子线程池（数据库操作不能在主线程）
    private Handler mainHandler; // 主线程处理器（更新UI）

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化原有计算器逻辑
        setupNumberButtons();
        setupOperatorButtons();
        setupClearButton();
        setupEqualButton();

        // 初始化历史记录模块
        initHistoryModule();
        // 绑定历史记录相关事件
        setupHistoryEvents();
        // 首次加载历史记录
        loadHistoryRecords();
    }

    /**
     * 初始化历史记录模块
     */
    private void initHistoryModule() {
        db = AppDatabase.getInstance(this);
        executorService = Executors.newSingleThreadExecutor(); // 单线程池，避免数据库操作并发问题
        mainHandler = new Handler(Looper.getMainLooper()); // 用于子线程更新UI
    }

    /**
     * 绑定历史记录相关事件（清空按钮）
     */
    private void setupHistoryEvents() {
        // 清空历史记录按钮点击事件
        binding.btnClearHistory.setOnClickListener(v -> {
            executorService.execute(() -> {
                // 子线程执行数据库操作
                db.recordDao().deleteAllRecords();
                // 主线程更新UI
                mainHandler.post(() -> {
                    binding.tvHistoryRecords.setText("暂无历史记录");
                    Toast.makeText(MainActivity.this, "历史记录已清空", Toast.LENGTH_SHORT).show();
                });
            });
        });
    }

    /**
     * 加载历史记录并展示到UI
     */
    private void loadHistoryRecords() {
        executorService.execute(() -> {
            // 子线程查询所有历史记录
            List<CalculationRecord> records = db.recordDao().getAllRecords();
            // 主线程更新UI
            mainHandler.post(() -> {
                if (records.isEmpty()) {
                    binding.tvHistoryRecords.setText("暂无历史记录");
                    return;
                }
                // 拼接记录字符串（每条记录占一行）
                StringBuilder historyText = new StringBuilder();
                for (CalculationRecord record : records) {
                    historyText.append(record.getExpression()).append("\n");
                }
                binding.tvHistoryRecords.setText(historyText.toString().trim());
            });
        });
    }

    /**
     * 保存运算记录到数据库
     * @param expression 运算表达式（如 "1+2=3"）
     */
    private void saveCalculationRecord(String expression) {
        executorService.execute(() -> {
            // 创建记录对象（当前时间戳作为运算时间）
            CalculationRecord record = new CalculationRecord(expression, System.currentTimeMillis());
            // 插入数据库
            db.recordDao().insertRecord(record);
            // 保存后刷新历史记录展示
            loadHistoryRecords();
        });
    }

    // ------------------- 原有计算器方法修改（仅修改等号按钮逻辑，新增保存记录） -------------------
    private void setupEqualButton() {
        binding.btnEqual.setOnClickListener(v -> {
            if (!currentNumber.isEmpty() && !currentOperator.isEmpty()) {
                double currentNum = Double.parseDouble(currentNumber);
                double result = calculate(previousResult, currentNum, currentOperator);

                if (Double.isNaN(result)) {
                    return;
                }

                String resultStr = formatResult(result);
                updateResultText(resultStr);

                // 新增：保存运算记录到数据库
                String expression = previousResult + currentOperator + currentNum + "=" + resultStr;
                saveCalculationRecord(expression);

                previousResult = result;
                currentNumber = "";
                isCalculated = true;
            }
        });
    }

    // ------------------- 以下为原有计算器核心方法（无需修改） -------------------
    private void setupNumberButtons() {
        List<android.widget.Button> numberButtons = List.of(
                binding.btn0, binding.btn1, binding.btn2, binding.btn3,
                binding.btn4, binding.btn5, binding.btn6, binding.btn7,
                binding.btn8, binding.btn9
        );

        for (android.widget.Button button : numberButtons) {
            button.setOnClickListener(v -> {
                if (isCalculated) {
                    currentNumber = "";
                    isCalculated = false;
                }
                currentNumber += button.getText().toString();
                updateResultText(currentNumber);
            });
        }
    }

    private void setupOperatorButtons() {
        binding.btnPlus.setOnClickListener(v -> handleOperator("+"));
        binding.btnMinus.setOnClickListener(v -> handleOperator("-"));
        binding.btnMultiply.setOnClickListener(v -> handleOperator("×"));
        binding.btnDivide.setOnClickListener(v -> handleOperator("/"));
    }

    private void handleOperator(String op) {
        if (!currentNumber.isEmpty()) {
            double currentNum = Double.parseDouble(currentNumber);
            if (currentOperator.isEmpty()) {
                previousResult = currentNum;
            } else {
                previousResult = calculate(previousResult, currentNum, currentOperator);
                if (Double.isNaN(previousResult)) {
                    return;
                }
                updateResultText(formatResult(previousResult));
            }
            currentNumber = "";
        }
        currentOperator = op;
        isCalculated = false;
    }

    private void setupClearButton() {
        binding.btnClear.setOnClickListener(v -> {
            currentNumber = "";
            previousResult = 0.0;
            currentOperator = "";
            isCalculated = false;
            updateResultText("0");
        });
    }

    private double calculate(double num1, double num2, String op) {
        double result = 0.0;
        switch (op) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "×":
                result = num1 * num2;
                break;
            case "/":
                if (num2 == 0.0) {
                    updateResultText("错误（除0）");
                    return Double.NaN;
                } else {
                    result = num1 / num2;
                }
                break;
            default:
                result = num1;
                break;
        }
        return result;
    }

    private String formatResult(double result) {
        if (result % 1 == 0) {
            return String.valueOf((int) result);
        } else {
            String temp = String.format("%.6f", result);
            temp = temp.replaceAll("0*$", "");
            temp = temp.replaceAll("\\.$", "");
            return temp;
        }
    }

    private void updateResultText(String text) {
        binding.tvResult.setText(text);
    }

    /**
     * 页面销毁时关闭线程池，避免内存泄漏
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}