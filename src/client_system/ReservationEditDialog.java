// @5 予約変更機能で新たに追加したクラス
package client_system;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ReservationEditDialog extends Dialog implements ActionListener, ItemListener, WindowListener {

	boolean	canceled;								// 予約変更キャンセルステータス（キャンセル：true）
	ReservationControl	rc;							// ReservationControlインスタンス保存用
	String	reservationId;							// 変更対象の予約ID（空き状況から自分自身を除外するため）

	// 入力用コンポーネント
	ChoiceFacility	choiceFacility;					// 教室選択用ボックス
	Button	buttonPrevDay, buttonNextDay;			// 予約日の前日・翌日ボタン
	Label	labelDate;								// 予約日表示ラベル（YYYY年MM月DD日）
	AvailabilityCanvas	canvas;						// 空き状況表示キャンバス
	// 時刻ステッパー（＋／－ボタンと値表示ラベル）
	Button	bSHUp, bSHDown, bSMUp, bSMDown;			// 開始時・開始分の増減ボタン
	Button	bEHUp, bEHDown, bEMUp, bEMDown;			// 終了時・終了分の増減ボタン
	Label	lSH, lSM, lEH, lEM;						// 開始時・開始分・終了時・終了分の値表示
	Label	labelWarn;								// 重複警告等のメッセージ表示ラベル
	Button	buttonOK;								// 変更実行ボタン
	Button	buttonCancel;							// キャンセルボタン

	// 状態（時刻は全て0時からの経過分で保持する）
	Calendar	date;								// 表示中の予約日
	int		openMin, closeMin;						// 選択教室の利用可能開始・終了（分）
	int		startMin, endMin;						// 選択中の利用開始・終了（分）
	ArrayList<int[]>	busy = new ArrayList<int[]>();	// 表示中の教室・日付の予約済み時間帯（自分自身を除く）

	public ReservationEditDialog(Frame owner, ReservationControl rc, String[] target) {
		// 基底クラスのコンストラクタを呼び出す（target={id,facility,day,start,end}）
		super(owner, "予約変更", true);

		this.rc = rc;
		this.reservationId = target[0];
		canceled = true;								// 初期値キャンセルを設定

		// 教室選択ボックスの生成（変更対象の教室を初期選択）
		List<String> facilityId = new ArrayList<String>();
		facilityId		= rc.getFacilityId();
		choiceFacility	= new ChoiceFacility(facilityId);
		choiceFacility.select(target[1]);

		// 予約日の初期値（変更対象の利用日）をCalendarに設定
		date = Calendar.getInstance();
		date.clear();
		date.set(Integer.parseInt(target[2].substring(0, 4)),
				 Integer.parseInt(target[2].substring(5, 7)) - 1,
				 Integer.parseInt(target[2].substring(8, 10)));

		// 開始・終了時刻の初期値（変更対象の時刻）を分に変換して設定
		startMin	= toMinute(target[3]);
		endMin		= toMinute(target[4]);

		// 部品生成
		buttonPrevDay	= new Button("前日");
		buttonNextDay	= new Button("翌日");
		labelDate		= new Label("", Label.CENTER);
		canvas			= new AvailabilityCanvas();
		bSHUp = new Button("+");	bSHDown = new Button("-");
		bSMUp = new Button("+");	bSMDown = new Button("-");
		bEHUp = new Button("+");	bEHDown = new Button("-");
		bEMUp = new Button("+");	bEMDown = new Button("-");
		lSH = new Label("", Label.CENTER);	lSM = new Label("", Label.CENTER);
		lEH = new Label("", Label.CENTER);	lEM = new Label("", Label.CENTER);
		labelWarn	= new Label("", Label.CENTER);
		buttonOK	= new Button("予約実行");					// 仕様書3.7の図の表記に合わせる
		buttonCancel= new Button("キャンセル");

		// 上部パネル：教室選択＋予約日（前日・翌日ボタン付き）
		Panel panelNorth = new Panel();
		panelNorth.add(new Label("教室"));
		panelNorth.add(choiceFacility);
		panelNorth.add(new Label("　予約日"));
		panelNorth.add(buttonPrevDay);
		panelNorth.add(labelDate);
		panelNorth.add(buttonNextDay);

		// 中央パネル：空き状況キャンバス
		Panel panelCenter = new Panel();
		panelCenter.add(canvas);

		// 時刻設定パネル：開始・終了の時・分ステッパー
		Panel panelTime = new Panel();
		panelTime.add(new Label("開始"));
		panelTime.add(makeStepper(bSHUp, lSH, bSHDown));
		panelTime.add(new Label("時"));
		panelTime.add(makeStepper(bSMUp, lSM, bSMDown));
		panelTime.add(new Label("分　～　終了"));
		panelTime.add(makeStepper(bEHUp, lEH, bEHDown));
		panelTime.add(new Label("時"));
		panelTime.add(makeStepper(bEMUp, lEM, bEMDown));
		panelTime.add(new Label("分"));

		// ボタンパネル
		Panel panelButton = new Panel();
		panelButton.add(buttonCancel);
		panelButton.add(new Label("   "));
		panelButton.add(buttonOK);

		// 下部パネル：時刻設定＋警告メッセージ＋ボタンを縦に配置
		Panel panelSouth = new Panel(new BorderLayout());
		panelSouth.add(panelTime, BorderLayout.NORTH);
		panelSouth.add(labelWarn, BorderLayout.CENTER);
		panelSouth.add(panelButton, BorderLayout.SOUTH);

		// ダイアログ全体のレイアウト
		setLayout(new BorderLayout());
		add(panelNorth, BorderLayout.NORTH);
		add(panelCenter, BorderLayout.CENTER);
		add(panelSouth, BorderLayout.SOUTH);

		// リスナ登録
		buttonPrevDay.addActionListener(this);
		buttonNextDay.addActionListener(this);
		bSHUp.addActionListener(this);	bSHDown.addActionListener(this);
		bSMUp.addActionListener(this);	bSMDown.addActionListener(this);
		bEHUp.addActionListener(this);	bEHDown.addActionListener(this);
		bEMUp.addActionListener(this);	bEMDown.addActionListener(this);
		buttonOK.addActionListener(this);
		buttonCancel.addActionListener(this);
		choiceFacility.addItemListener(this);
		addWindowListener(this);

		// 選択教室の利用可能時間と予約済み時間帯を読み込み，表示を初期化
		loadFacilityData();
		refresh();

		// 大きさの設定，ウィンドウのサイズ変更不可の設定
		setBounds(100, 100, 580, 400);
		setResizable(false);
	}

	//// ＋／値／－を縦に並べたステッパーパネルを作る
	private Panel makeStepper(Button up, Label value, Button down) {
		Panel p = new Panel(new GridLayout(3, 1, 0, 0));
		p.add(up);
		p.add(value);
		p.add(down);
		return p;
	}

	//// "HH:MM:SS"形式の時刻文字列を0時からの経過分に変換する
	private int toMinute(String time) {
		return Integer.parseInt(time.substring(0, 2)) * 60 + Integer.parseInt(time.substring(3, 5));
	}

	//// 選択中の教室の利用可能時間と，表示中日付の予約済み時間帯を読み込む
	private void loadFacilityData() {
		String facility = choiceFacility.getSelectedItem();
		// 利用可能開始・終了時刻を取得して分に変換
		int[][] availableTime = rc.getAvailableTime(facility);
		openMin		= availableTime[0][0] * 60 + availableTime[0][1];
		closeMin	= availableTime[1][0] * 60 + availableTime[1][1];
		// 開始・終了時刻を利用可能範囲内に収める
		if (startMin < openMin)		startMin = openMin;
		if (endMin > closeMin)		endMin = closeMin;
		if (startMin >= endMin) {						// 収めた結果逆転した場合は利用可能範囲全体にリセット
			startMin	= openMin;
			endMin		= closeMin;
		}
		// 表示中の教室・日付の予約済み時間帯を取得（変更対象の自分自身は除く）
		busy = rc.getReservationTimes(facility, getDateStr(), reservationId);
	}

	//// 表示中の予約日を"yyyy-MM-dd"形式で返す
	public String getDateStr() {
		return String.format("%04d-%02d-%02d",
				date.get(Calendar.YEAR), date.get(Calendar.MONTH) + 1, date.get(Calendar.DAY_OF_MONTH));
	}

	//// 選択されている教室IDを返す
	public String getFacility() {
		return choiceFacility.getSelectedItem();
	}

	//// 選択中の利用開始時刻を"HH:mm:00"形式で返す
	public String getStartTime() {
		return String.format("%02d:%02d:00", startMin / 60, startMin % 60);
	}

	//// 選択中の利用終了時刻を"HH:mm:00"形式で返す
	public String getEndTime() {
		return String.format("%02d:%02d:00", endMin / 60, endMin % 60);
	}

	//// 選択中の時間帯が予約済み時間帯と重なっているかを判定する
	//// （既存機能と同様，開始・終了時刻が一致する場合も重なりとして扱う）
	private boolean isOverlapped() {
		for (int[] b : busy) {
			if (startMin <= b[1] && b[0] <= endMin) {
				return true;
			}
		}
		return false;
	}

	//// 日付表示・時刻表示・空き状況・警告メッセージを最新状態に更新する
	private void refresh() {
		labelDate.setText(String.format("%04d年%02d月%02d日",
				date.get(Calendar.YEAR), date.get(Calendar.MONTH) + 1, date.get(Calendar.DAY_OF_MONTH)));
		lSH.setText(String.format("%02d", startMin / 60));
		lSM.setText(String.format("%02d", startMin % 60));
		lEH.setText(String.format("%02d", endMin / 60));
		lEM.setText(String.format("%02d", endMin % 60));
		// 重なりがある場合は警告を表示し，変更実行ボタンを無効化する
		if (isOverlapped()) {
			labelWarn.setText("既にある予約に重なっています");
			buttonOK.setEnabled(false);
		} else {
			labelWarn.setText("");
			buttonOK.setEnabled(true);
		}
		canvas.repaint();
	}

	//// 予約日をnだけ進める（負数で戻す）。翌日より前へは移動させない
	private void stepDay(int n) {
		// 翌日（本日+1日）の0時を求める
		Calendar tomorrow = Calendar.getInstance();
		tomorrow.set(Calendar.HOUR_OF_DAY, 0);
		tomorrow.set(Calendar.MINUTE, 0);
		tomorrow.set(Calendar.SECOND, 0);
		tomorrow.set(Calendar.MILLISECOND, 0);
		tomorrow.add(Calendar.DAY_OF_MONTH, 1);

		date.add(Calendar.DAY_OF_MONTH, n);
		// 移動先が翌日より前の場合は翌日に設定する（新規予約と同様，予約変更も翌日以降のみ）
		if (date.before(tomorrow)) {
			date.setTimeInMillis(tomorrow.getTimeInMillis());
		}
		// 日付が変わったので予約済み時間帯を再取得して表示更新
		busy = rc.getReservationTimes(getFacility(), getDateStr(), reservationId);
		refresh();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == buttonPrevDay) {
			stepDay(-1);
		} else if (e.getSource() == buttonNextDay) {
			stepDay(1);
		// 開始時刻（時：±60分，分：±15分）。利用可能開始以降かつ終了時刻より前の範囲でのみ変更
		} else if (e.getSource() == bSHUp || e.getSource() == bSHDown
				|| e.getSource() == bSMUp || e.getSource() == bSMDown) {
			int step = (e.getSource() == bSHUp || e.getSource() == bSHDown) ? 60 : 15;
			int d = (e.getSource() == bSHUp || e.getSource() == bSMUp) ? step : -step;
			int v = startMin + d;
			if (v >= openMin && v < endMin) {
				startMin = v;
				refresh();
			}
		// 終了時刻（時：±60分，分：±15分）。開始時刻より後かつ利用可能終了以前の範囲でのみ変更
		} else if (e.getSource() == bEHUp || e.getSource() == bEHDown
				|| e.getSource() == bEMUp || e.getSource() == bEMDown) {
			int step = (e.getSource() == bEHUp || e.getSource() == bEHDown) ? 60 : 15;
			int d = (e.getSource() == bEHUp || e.getSource() == bEMUp) ? step : -step;
			int v = endMin + d;
			if (v > startMin && v <= closeMin) {
				endMin = v;
				refresh();
			}
		} else if (e.getSource() == buttonOK) {
			canceled = false;
			setVisible(false);
			dispose();
		} else if (e.getSource() == buttonCancel) {
			setVisible(false);
			dispose();
		}
	}

	@Override
	public void itemStateChanged(ItemEvent e) {
		// 選択された教室が変わったとき：利用可能時間と予約済み時間帯を再取得して表示更新
		if (e.getSource() == choiceFacility) {
			loadFacilityData();
			refresh();
		}
	}

	//// 空き状況を15分刻みのマス目で描画するキャンバス
	//// 　白：空き　灰：予約済み　青：選択中　赤：選択中だが予約済みと重なっている
	class AvailabilityCanvas extends Canvas {
		static final int COLS = 16;					// 1行あたりのマス数（4時間分）
		static final int CW = 32, CH = 22;			// マスの幅・高さ（ピクセル）
		static final int MX = 8, MY = 4;			// 描画開始位置の余白

		AvailabilityCanvas() {
			setBackground(Color.WHITE);
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(MX * 2 + COLS * CW, MY * 2 + 4 * CH + 16);
		}

		//// マス（t～t+15分）が予約済み時間帯と重なっているか
		private boolean cellBusy(int t) {
			for (int[] b : busy) {
				if (b[0] < t + 15 && t < b[1]) {
					return true;
				}
			}
			return false;
		}

		@Override
		public void paint(Graphics g) {
			int slots = (closeMin - openMin) / 15;	// 利用可能時間内の15分マスの総数
			for (int i = 0; i < slots; i++) {
				int t = openMin + i * 15;			// このマスの開始時刻（分）
				int x = MX + (i % COLS) * CW;
				int y = MY + (i / COLS) * CH;
				// マスの状態に応じて塗り色を決定
				boolean sel = (t >= startMin && t < endMin);	// 選択中の時間帯か
				if (sel && cellBusy(t)) {
					g.setColor(new Color(255, 150, 150));		// 選択中かつ予約済み（重なり）：赤
				} else if (cellBusy(t)) {
					g.setColor(new Color(200, 200, 200));		// 予約済み：灰
				} else if (sel) {
					g.setColor(new Color(150, 190, 255));		// 選択中：青
				} else {
					g.setColor(Color.WHITE);					// 空き：白
				}
				g.fillRect(x, y, CW, CH);
				g.setColor(Color.GRAY);
				g.drawRect(x, y, CW, CH);
				// 正時のマスには「時」の数字を表示
				if (t % 60 == 0) {
					g.setColor(Color.DARK_GRAY);
					g.drawString(String.valueOf(t / 60), x + 3, y + CH - 7);
				}
			}
			// 凡例の表示
			int ly = MY + ((slots + COLS - 1) / COLS) * CH + 12;
			g.setColor(Color.DARK_GRAY);
			g.drawString("灰：予約済み　青：選択中　赤：予約済みと重なり", MX, ly);
		}
	}

	// ==== WindowListener ====
	@Override public void windowClosing(WindowEvent e) { setVisible(false); dispose(); }
	@Override public void windowOpened(WindowEvent e) {}
	@Override public void windowClosed(WindowEvent e) {}
	@Override public void windowIconified(WindowEvent e) {}
	@Override public void windowDeiconified(WindowEvent e) {}
	@Override public void windowActivated(WindowEvent e) {}
	@Override public void windowDeactivated(WindowEvent e) {}
}
