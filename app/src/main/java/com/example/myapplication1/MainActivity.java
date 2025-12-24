package com.example.myapplication1;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import com.example.myapplication1.databinding.ActivityMainBinding;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    // 当前输入的数字（支持小数点）
    private String currentNumber = "";
    // 上一次运算的结果/初始数字
    private double previousResult = 0.0;
    // 当前选择的运算符
    private String currentOperator = "";
    // 标记是否刚完成一次运算（用于连续运算时清空当前输入）
    private boolean isCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupNumberButtons();
        setupOperatorButtons();
        setupClearButton();
        setupEqualButton();
        setupDecimalButton(); // 新增小数点支持
    }

    /**
     * 绑定0-9数字键和小数点键的点击事件
     */
    private void setupNumberButtons() {
        List<android.widget.Button> numberButtons = List.of(
                binding.btn0, binding.btn1, binding.btn2, binding.btn3,
                binding.btn4, binding.btn5, binding.btn6, binding.btn7,
                binding.btn8, binding.btn9
        );

        for (android.widget.Button button : numberButtons) {
            button.setOnClickListener(v -> {
                // 若刚完成运算，点击数字时清空当前输入，重新开始
                if (isCalculated) {
                    currentNumber = "";
                    isCalculated = false;
                }
                currentNumber += button.getText().toString();
                updateResultText(currentNumber);
            });
        }
    }

    /**
     * 新增：绑定小数点键（需在布局中添加btn_decimal按钮，若不需要可删除此方法）
     * 若布局中没有小数点键，可注释此方法，不影响核心功能
     */
    private void setupDecimalButton() {
        // 注意：需在activity_main.xml中添加id为btn_decimal的Button（文本为.）
        // 若未添加，可注释以下代码
        /*
        binding.btnDecimal.setOnClickListener(v -> {
            // 避免重复输入小数点
            if (!currentNumber.contains(".")) {
                // 若当前输入为空，默认补0（如 . → 0.）
                if (currentNumber.isEmpty()) {
                    currentNumber = "0.";
                } else {
                    currentNumber += ".";
                }
                updateResultText(currentNumber);
            }
        });
        */
    }

    /**
     * 绑定+、-、×、/运算符键的点击事件（支持连续运算）
     */
    private void setupOperatorButtons() {
        // 加号按钮
        binding.btnPlus.setOnClickListener(v -> handleOperator("+"));
        // 减号按钮
        binding.btnMinus.setOnClickListener(v -> handleOperator("-"));
        // 乘号按钮
        binding.btnMultiply.setOnClickListener(v -> handleOperator("×"));
        // 除号按钮
        binding.btnDivide.setOnClickListener(v -> handleOperator("/"));
    }

    /**
     * 处理运算符点击逻辑：连续运算时先执行上一次运算
     * @param op 新选择的运算符
     */
    private void handleOperator(String op) {
        // 若当前有输入的数字，先执行上一次的运算（如果有）
        if (!currentNumber.isEmpty()) {
            double currentNum = Double.parseDouble(currentNumber);
            // 第一次选择运算符时，将当前数字赋值给previousResult
            if (currentOperator.isEmpty()) {
                previousResult = currentNum;
            } else {
                // 非第一次选择运算符，先执行上一次的运算
                previousResult = calculate(previousResult, currentNum, currentOperator);
                // 处理除0错误
                if (previousResult == Double.NaN) {
                    return;
                }
                // 更新显示为上一次运算的结果
                updateResultText(formatResult(previousResult));
            }
            // 清空当前输入，准备输入下一个数字
            currentNumber = "";
        }
        // 更新当前运算符
        currentOperator = op;
        // 重置运算标记
        isCalculated = false;
    }

    /**
     * 绑定清除键（C）的点击事件，重置所有数据
     */
    private void setupClearButton() {
        binding.btnClear.setOnClickListener(v -> {
            currentNumber = "";
            previousResult = 0.0;
            currentOperator = "";
            isCalculated = false;
            updateResultText("0");
        });
    }

    /**
     * 绑定等于键（=）的点击事件，执行最终运算（支持连续等号运算）
     */
    private void setupEqualButton() {
        binding.btnEqual.setOnClickListener(v -> {
            if (!currentNumber.isEmpty() && !currentOperator.isEmpty()) {
                double currentNum = Double.parseDouble(currentNumber);
                double result = calculate(previousResult, currentNum, currentOperator);

                // 处理除0错误
                if (result == Double.NaN) {
                    return;
                }

                // 格式化结果并显示
                String resultStr = formatResult(result);
                updateResultText(resultStr);

                // 连续等号支持：将结果作为下一次运算的初始值，保留运算符和当前数字
                previousResult = result;
                currentNumber = "";
                isCalculated = true; // 标记已完成运算
            }
        });
    }

    /**
     * 核心计算方法：根据运算符执行运算（适配Java 11及以下版本）
     * @param num1 第一个数
     * @param num2 第二个数
     * @param op 运算符
     * @return 运算结果（除0时返回Double.NaN）
     */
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
                    // 除0错误提示
                    updateResultText("错误（除0）");
                    return Double.NaN; // 表示错误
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

    /**
     * 格式化结果：整数显示为整数，小数显示为小数
     * @param result 运算结果
     * @return 格式化后的字符串
     */
    private String formatResult(double result) {
        if (result % 1 == 0) {
            return String.valueOf((int) result);
        } else {
            // 保留6位小数，避免显示过多小数位
            return String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
        }
    }

    /**
     * 更新结果文本框的显示内容
     */
    private void updateResultText(String text) {
        binding.tvResult.setText(text);
    }
}