// @5 予約変更機能で新たに追加したクラス
package client_system;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Panel;
import java.awt.TextArea;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

public class ReservationDeleteDialog extends Dialog implements ActionListener, WindowListener {

	boolean		confirmed = false;				// 削除確定ステータス（決定ボタン押下：true）

	TextArea	textConfirm;					// 削除確認表示エリア
	Button		buttonOK;						// 決定ボタン
	Button		buttonCancel;					// キャンセルボタン

	public ReservationDeleteDialog(Frame parent, String[] target) {
		super(parent, "削除確認", true);			// モーダルダイアログとして生成（target={id,facility,day,start,end}）

		// 利用日(yyyy-mm-dd)を「YYYY年MM月DD日」形式に変換（予約リスト・操作選択の表示形式と統一）
		String rday = target[2].substring(0, 4) + "年" + target[2].substring(5, 7) + "月" + target[2].substring(8, 10) + "日";

		// 削除確認表示エリア（固定メッセージ＋対象の予約内容を表示）
		textConfirm = new TextArea("", 3, 40, TextArea.SCROLLBARS_NONE);
		textConfirm.setEditable(false);
		textConfirm.setText(
			"以下の予約を削除しますか？\n"
		  + "\n"
		  + rday + " " + target[3].substring(0, 5) + "～" + target[4].substring(0, 5) + " " + target[1] + "教室");

		// ボタン生成（仕様書3.6：決定ボタン「はい」，キャンセルボタン「いいえ」）
		buttonOK	 = new Button("はい");
		buttonCancel = new Button("いいえ");

		// パネル配置（仕様書のレイアウト通り「はい」を左，「いいえ」を右に配置）
		Panel panelCenter = new Panel();
		panelCenter.add(textConfirm);
		Panel panelSouth = new Panel(new FlowLayout(FlowLayout.RIGHT));	// 仕様書3.6の図に合わせ右下寄せ
		panelSouth.add(buttonOK);
		panelSouth.add(buttonCancel);

		setLayout(new BorderLayout());
		add(panelCenter, BorderLayout.CENTER);
		add(panelSouth, BorderLayout.SOUTH);

		// リスナ登録
		buttonOK.addActionListener(this);
		buttonCancel.addActionListener(this);
		addWindowListener(this);

		// 位置とサイズの設定（サイズ変更不可）
		setBounds(100, 100, 350, 150);
		setResizable(false);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == buttonOK) {
			confirmed = true;					// 削除を確定して閉じる
		}
		// 決定・キャンセルいずれの場合も本ダイアログを閉じる（キャンセル時はconfirmed=falseのまま）
		setVisible(false);
		dispose();
	}

	// ==== WindowListener ====
	@Override public void windowClosing(WindowEvent e) { setVisible(false); dispose(); }	// ×ボタンはキャンセル扱い
	@Override public void windowOpened(WindowEvent e) {}
	@Override public void windowClosed(WindowEvent e) {}
	@Override public void windowIconified(WindowEvent e) {}
	@Override public void windowDeiconified(WindowEvent e) {}
	@Override public void windowActivated(WindowEvent e) {}
	@Override public void windowDeactivated(WindowEvent e) {}
}
