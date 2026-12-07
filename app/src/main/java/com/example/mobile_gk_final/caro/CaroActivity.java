package com.example.mobile_gk_final.caro;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.mobile_gk_final.R;
import com.example.mobile_gk_final.util.AnimUtils;
import com.example.mobile_gk_final.util.FeatureNavigator;
import com.example.mobile_gk_final.util.ScreenHelper;

/** Controller Caro: nhận chạm ô, gọi Model và cập nhật bàn cờ, trạng thái, hộp thoại. */
public class CaroActivity extends AppCompatActivity {

    private final CaroGame game = new CaroGame();
    private CaroBoardView boardView;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caro);
        ScreenHelper.setupScreen(this, getString(R.string.app_name), false);
        FeatureNavigator.setupFeatureTabs(this, FeatureNavigator.Feature.CARO);

        tvStatus = findViewById(R.id.tvStatus);
        FrameLayout container = findViewById(R.id.boardContainer);

        boardView = new CaroBoardView(this);
        boardView.setOnCellClickListener(this::onCellClick);
        container.addView(boardView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));

        container.post(() -> {
            int available = Math.min(
                    container.getWidth() - container.getPaddingLeft() - container.getPaddingRight(),
                    container.getHeight() - container.getPaddingTop() - container.getPaddingBottom());
            boardView.buildBoard(CaroGame.SIZE, available);
            renderBoard();
        });

        findViewById(R.id.btnNewGame).setOnClickListener(v -> startNewGame());
        updateStatus();
        AnimUtils.staggerIn(tvStatus, container, findViewById(R.id.btnNewGame));
    }

    /** Xử lý chạm ô; nước đi không hợp lệ thì bỏ qua. */
    private void onCellClick(int row, int col) {
        if (!game.play(row, col)) {
            return;
        }
        boardView.placeMark(row, col, game.getCell(row, col));
        updateStatus();
        if (game.isGameOver()) {
            boardView.setBoardEnabled(false);
            boardView.highlightCells(game.getWinningCells());
            boardView.postDelayed(() -> {
                if (!isFinishing()) {
                    showResultDialog();
                }
            }, 900);
        }
    }

    private void renderBoard() {
        for (int r = 0; r < CaroGame.SIZE; r++) {
            for (int c = 0; c < CaroGame.SIZE; c++) {
                boardView.setCell(r, c, game.getCell(r, c));
            }
        }
        boardView.setBoardEnabled(!game.isGameOver());
    }

    private void updateStatus() {
        if (game.isGameOver()) {
            tvStatus.setText(getResultText());
            AnimUtils.pulse(tvStatus);
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
        } else {
            tvStatus.setText("Lượt: " + game.getCurrentPlayer());
            int color = game.getCurrentPlayer() == CaroGame.X ? R.color.caro_x : R.color.caro_o;
            tvStatus.setTextColor(ContextCompat.getColor(this, color));
        }
    }

    private String getResultText() {
        if (game.isDraw()) {
            return "Hòa";
        }
        return game.getWinner() + " thắng";
    }

    private void showResultDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Kết thúc ván")
                .setMessage(getResultText())
                .setPositiveButton("Chơi lại", (dialog, which) -> startNewGame())
                .setNegativeButton("Đóng", null)
                .show();
    }

    /** Ván mới: bàn trống, X đi trước. */
    private void startNewGame() {
        game.newGame();
        boardView.clearBoard();
        boardView.setBoardEnabled(true);
        updateStatus();
        AnimUtils.pulse(tvStatus);
    }
}
