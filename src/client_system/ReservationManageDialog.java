package client_system;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Label;
import java.awt.List;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.ArrayList;
import java.util.Calendar;								// @5 月送り計算用

public class ReservationManageDialog extends Dialog implements ActionListener, WindowListener {

	ReservationControl	rc;								// Controlインスタンス保存
	String				resultMessage = "";			// 変更/削除の結果（manageReservationが読む）

	TextField	tfSelfYear;									// 年入力
	TextField	tfSelfMonth;								// 月入力
	Button		buttonList;								// "表示"ボタン
	Button		buttonPrevMonth;						// @5 "前月"ボタン
	Button		buttonNextMonth;						// @5 "翌月"ボタン
	List		listReservation;						// 予約一覧（行選択用）
	ArrayList<String[]>	rows = new ArrayList<String[]>();	// 表示中の予約データ（listと同じ並び）

	Panel	panelNorth;
	Panel	panelCenter;

	Frame	parent;									// ChoiceDialog生成用

	public ReservationManageDialog(Frame parent, ReservationControl rc, String year, String month) {
		super(parent, "予約リスト", true);				// モーダルダイアログとして生成
		this.parent = parent;
		this.rc = rc;

		// 部品生成（@5 年月には最古予約の年月を初期値として設定）
		tfSelfYear			= new TextField(year, 4);
		tfSelfMonth			= new TextField(month, 2);
		buttonList		= new Button("表示");
		buttonPrevMonth	= new Button("前月");			// @5 前月ボタン生成
		buttonNextMonth	= new Button("翌月");			// @5 翌月ボタン生成
		listReservation	= new List(15);					// 表示行数15

		// 上部パネル：前月ボタン＋年月入力＋翌月ボタン＋表示ボタン
		panelNorth = new Panel();
		panelNorth.add(buttonPrevMonth);				// @5 前月ボタンを付加
		panelNorth.add(tfSelfYear);
		panelNorth.add(new Label("年"));
		panelNorth.add(tfSelfMonth);
		panelNorth.add(new Label("月"));
		panelNorth.add(buttonNextMonth);				// @5 翌月ボタンを付加
		panelNorth.add(buttonList);

		// 中央パネル：予約一覧
		panelCenter = new Panel(new BorderLayout());
		panelCenter.add(listReservation, BorderLayout.CENTER);

		// レイアウト設定
		setLayout(new BorderLayout());
		add(panelNorth, BorderLayout.NORTH);
		add(panelCenter, BorderLayout.CENTER);

		// リスナ登録
		buttonList.addActionListener(this);
		buttonPrevMonth.addActionListener(this);		// @5 前月ボタンをリスナに登録
		buttonNextMonth.addActionListener(this);		// @5 翌月ボタンをリスナに登録
		listReservation.addActionListener(this);		// 行のダブルクリックで発火
		addWindowListener(this);

		// @5 初期年月の予約一覧を表示（開いた時点で最古予約の月が表示される）
		showList();
	}

	//// @5 年月入力欄の値で予約一覧を表示する
	private void showList() {
		rows = rc.getMyReservationList(tfSelfYear.getText(), tfSelfMonth.getText());
		listReservation.removeAll();
		if (rows.isEmpty()) {
			listReservation.add("予約はありません。");
		} else {
			for (String[] r : rows) {
				// @5 利用日(yyyy-mm-dd)を「YYYY年MM月DD日」形式に変換して表示
				// 例: 2026年07月31日 10:00～12:00 371教室
				String rday = r[2].substring(0, 4) + "年" + r[2].substring(5, 7) + "月" + r[2].substring(8, 10) + "日";
				listReservation.add(
					rday + " " + r[3].substring(0, 5) + "～" + r[4].substring(0, 5) + " " + r[1] + "教室");
			}
		}
	}

	//// @5 年月入力欄をnか月分進める（負数で戻す）。年をまたぐ繰り上げ・繰り下げはCalendarが行う
	private void stepMonth(int n) {
		int y, m;
		try {
			y = Integer.parseInt(tfSelfYear.getText().trim());
			m = Integer.parseInt(tfSelfMonth.getText().trim());
		} catch (NumberFormatException e) {
			return;										// 年月が数値でない場合は何もしない
		}
		Calendar cal = Calendar.getInstance();
		cal.clear();
		cal.set(y, m - 1, 1);							// 月は0始まりのため-1。日は1日固定で月送りのみ行う
		cal.add(Calendar.MONTH, n);

		// @5 変更・削除対象は翌日以降の予約のみのため、今月より前へは移動させない（今月で止める）
		Calendar now = Calendar.getInstance();
		if (cal.get(Calendar.YEAR) < now.get(Calendar.YEAR)
			|| (cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
				&& cal.get(Calendar.MONTH) < now.get(Calendar.MONTH))) {
			cal.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), 1);
		}

		tfSelfYear.setText(String.valueOf(cal.get(Calendar.YEAR)));
		tfSelfMonth.setText(String.format("%02d", cal.get(Calendar.MONTH) + 1));
		showList();										// 移動先の月の一覧を表示
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// 「表示」ボタン：一覧を取得して表示
		if (e.getSource() == buttonList) {
			showList();
		// @5 「前月」ボタン：1か月戻して表示
		} else if (e.getSource() == buttonPrevMonth) {
			stepMonth(-1);
		// @5 「翌月」ボタン：1か月進めて表示
		} else if (e.getSource() == buttonNextMonth) {
			stepMonth(1);
		// 一覧の行をダブルクリック：操作選択ダイアログへ（Step 5で実装）
		} else if (e.getSource() == listReservation) {
			int idx = listReservation.getSelectedIndex();
			if (idx < 0 || rows.isEmpty() || idx >= rows.size()) {
				return;									// 「予約なし」行などは無視
			}
			String[] sel = rows.get(idx);			// 選んだ予約 {id,facility,day,start,end}
			// 操作選択ダイアログを開く
			ReservationChoiceDialog rcd = new ReservationChoiceDialog(parent, rc, sel);
			rcd.setBounds(150, 150, 350, 200);
			rcd.setResizable(false);
			rcd.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);
			rcd.setVisible(true);
			// 変更/削除が実行されたら、その結果を持って一覧も閉じMainFrameへ戻す
			if (!rcd.resultMessage.isEmpty()) {
				resultMessage = rcd.resultMessage;
				setVisible(false);
				dispose();
			}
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
