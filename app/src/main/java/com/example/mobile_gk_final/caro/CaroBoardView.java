package com.example.mobile_gk_final.caro;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.mobile_gk_final.util.AnimUtils;

import java.util.List;

import com.example.mobile_gk_final.R;

/** View bàn cờ Caro: tạo các ô bằng Java và hiển thị quân X, O. */
public class CaroBoardView extends GridLayout {

    public interface OnCellClickListener {
        void onCellClick(int row, int col);
    }

    private TextView[][] cells;
    private OnCellClickListener listener;
    private int lineWidthPx;

    public CaroBoardView(Context context) {
        super(context);
        init();
    }

    public CaroBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        lineWidthPx = Math.max(2, Math.round(getResources().getDisplayMetrics().density * 1.5f));
        setBackgroundColor(ContextCompat.getColor(getContext(), R.color.caro_grid));
        setPadding(lineWidthPx, lineWidthPx, 0, 0);
        setUseDefaultMargins(false);
    }

    public void setOnCellClickListener(OnCellClickListener listener) {
        this.listener = listener;
    }

    /** Tạo lưới ô vuông có đường kẻ dọc và ngang. */
    public void buildBoard(int size, int boardSizePx) {
        removeAllViews();
        setRowCount(size);
        setColumnCount(size);
        cells = new TextView[size][size];

        int cellSize = (boardSizePx - (size + 1) * lineWidthPx) / size;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                TextView cell = new TextView(getContext());
                cell.setGravity(Gravity.CENTER);
                cell.setTypeface(Typeface.DEFAULT_BOLD);
                cell.setTextSize(TypedValue.COMPLEX_UNIT_PX, cellSize * 0.6f);
                cell.setIncludeFontPadding(false);
                cell.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.caro_cell));
                cell.setClickable(true);

                final int row = r;
                final int col = c;
                cell.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onCellClick(row, col);
                    }
                });

                LayoutParams params = new LayoutParams(spec(r), spec(c));
                params.width = cellSize;
                params.height = cellSize;
                params.setMargins(0, 0, lineWidthPx, lineWidthPx);
                addView(cell, params);
                cells[r][c] = cell;
            }
        }
    }

    public void placeMark(int row, int col, char mark) {
        setCell(row, col, mark);
        if (cells != null) {
            AnimUtils.popIn(cells[row][col]);
        }
    }

    public void highlightCells(List<int[]> positions) {
        if (cells == null) {
            return;
        }
        int color = ContextCompat.getColor(getContext(), R.color.caro_win);
        for (int[] p : positions) {
            TextView cell = cells[p[0]][p[1]];
            cell.setBackgroundColor(color);
            AnimUtils.blink(cell);
        }
    }

    public void setCell(int row, int col, char mark) {
        if (cells == null) {
            return;
        }
        TextView cell = cells[row][col];
        if (mark == 'X') {
            cell.setText("X");
            cell.setTextColor(ContextCompat.getColor(getContext(), R.color.caro_x));
        } else if (mark == 'O') {
            cell.setText("O");
            cell.setTextColor(ContextCompat.getColor(getContext(), R.color.caro_o));
        } else {
            cell.setText("");
        }
    }

    public void setBoardEnabled(boolean enabled) {
        if (cells == null) {
            return;
        }
        int bg = ContextCompat.getColor(getContext(),
                enabled ? R.color.caro_cell : R.color.caro_cell_disabled);
        for (TextView[] row : cells) {
            for (TextView cell : row) {
                cell.setEnabled(enabled);
                cell.setBackgroundColor(bg);
            }
        }
    }

    public void clearBoard() {
        if (cells == null) {
            return;
        }
        for (TextView[] row : cells) {
            for (TextView cell : row) {
                cell.setText("");
                cell.setAlpha(1f);
            }
        }
        AnimUtils.fadeIn(this);
    }
}
