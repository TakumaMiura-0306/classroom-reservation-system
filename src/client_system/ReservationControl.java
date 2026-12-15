package client_system;

import java.awt.Dialog;
import java.awt.Frame;												// @5
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DateFormat;											// @2
import java.text.ParseException;										// @2
import java.text.SimpleDateFormat;										// @2
import	java.util.ArrayList;											// @1
import java.util.Calendar;												// @2

public class ReservationControl {
	// MySQLに接続するためのデータ（接続情報は環境変数 DB_URL / DB_USER / DB_PASSWORD から取得する）
	Connection	sqlCon;
	Statement	sqlStmt;
	String		sqlUserID	= System.getenv("DB_USER");									// ユーザID
	String		sqlPassword	= System.getenv("DB_PASSWORD");									// パスワード
	// 予約システムのユーザID及びLogin状態
	String		reservationUserID;
	private	boolean	flagLogin;											// ログイン状態(ログイン済:true)
	
	// ReservationControlクラスのコンストラクタ
	ReservationControl(){
		flagLogin = false;
	}
	
	// MySQLに接続するためのメソッド
	private	void	connectDB() {
		try {
			Class.forName( "com.mysql.cj.jdbc.Driver");					// MySQLのドライバをLoadする
			// MySQLに接続
			String	url = System.getenv("DB_URL");
			sqlCon	= DriverManager.getConnection( url, sqlUserID, sqlPassword);
			sqlStmt	= sqlCon.createStatement();							// Statement Objectを生成
		} catch(Exception e) {											// 例外発生時
			e.printStackTrace();										// Stack Traceを表示
		}
	}
	
	//// MySQLから切断するためのメソッド
	private	void	closeDB() {
		try {
			sqlStmt.close();											// Statement ObjectをCloseする
			sqlCon.close();												// MySQLとの接続を切る
		} catch( Exception e) {											// 例外発生時
			e.printStackTrace();										// StackTraceを表示
		}
	}
	
	//// ログイン・ログアウトボタンの処理
	public	String	loginLogout( MainFrame frame) {
		String	res = "";												// 結果表示エリアのメッセージをNullを結果で初期化
		if( flagLogin) {
			flagLogin	= false;
			frame.buttonLog.setLabel( " ログイン ");
			frame.tfLoginID.setText( "未ログイン");
		} else {
			// ログインダイアログ生成＋表示
			LoginDialog	ld	= new LoginDialog(frame);
			ld.setBounds( 100, 100, 350, 150);							// Windowの位置とサイズ設定
			ld.setResizable( false);									// Windowをサイズ固定化
			ld.setVisible( true);										// Windowを可視化
			ld.setModalityType( Dialog.ModalityType.APPLICATION_MODAL);// このWindowを閉じるまで他のWindowの操作禁止
			
			// IDとパスワードの入力がキャンセルされたら，Nullを結果として返し終了
			if( ld.canceled) {
				return	"";
			}
			
			// ユーザIDとパスワードが入力された場合の処理
			reservationUserID	= ld.tfUserID.getText();
			String	password	= ld.tfPassword.getText();
			
			connectDB();												// MySQLに接続
			try {
				// ユーザの情報を取得するクエリ
				String	sql = "SELECT * FROM db_reservation.user WHERE user_id = BINARY '" + reservationUserID + "';";
				System.out.println( sql);				// @@@@ デバッグ用SQLをコンソールに表示
				// クエリを実行して結果セットを取得
				ResultSet	rs	= sqlStmt.executeQuery( sql);
				// パスワードチェック
				if(rs.next()){
					String	password_from_db = rs.getString( "password");// DBに登録されているパスワードを取得
					if( password_from_db.equals( password)) {			// 入力パスワードが正しい時
						flagLogin	= true;								// ログイン済みに設定
						frame.buttonLog.setLabel( "ログアウト");		// ログインボタンの表示をログアウトに変更
						frame.tfLoginID.setText( reservationUserID);	// ログインユーザIDにログイン済みのIDを表示
					} else {											// パスワードが正しくない時
						res = "IDまたはパスワードが違います。";			// 結果表示エリアに表示するメッセージをセット
					}
				} else {												// 非登録ユーザの時
					res = "IDが違います。";								// 結果表示エリアに表示するメッセージをセット
				}
			} catch( Exception e) {										// 例外発生時
				e.printStackTrace();									// StackTraceを表示
			}
			closeDB();													// MySQLの接続を切断
		}
		return	res;
	}
	
	//// @1 教室概要ボタン押下時の処理を行うメソッド
	public	String	getFacilityExplanation( String facility_id) {		// @1
		String		res = "";											// @1 戻り値変数の初期化
		String		exp	= "";											// @1 explanationを入れる変数の宣言
		String		openTime	= "";									// @1 open_timeを入れる変数の宣言
		String		closeTime	= "";									// @1 close_timeを入れる変数の宣言
		connectDB();													// @1 MySQLに接続
		try {															// @1
			String	sql = "SELECT * FROM db_reservation.facility WHERE facility_id = '" + facility_id + "';";	// @1
			ResultSet	rs = sqlStmt.executeQuery( sql);				// @1 選択された教室IDと同じレコードを抽出
			if( rs.next()) {											// @1 1件目のレコードを取得
				exp			= rs.getString( "explanation");				// @1 explanation属性データを取得
				openTime	= rs.getString( "open_time");				// @1 open_time属性データの取得
				closeTime	= rs.getString( "close_time");				// @1 close_time属性データの取得
				// @1 教室概要データの作成
				res = exp + "　利用可能時間：" + openTime.substring( 0,5) + "～" + closeTime.substring( 0,5);	// @1
			} else {													// @1 該当するレコードが無い場合
				res = "教室番号が違います。";							// @1 結果表示エリアに表示する文言をセット
			}															// @1
		} catch( Exception e) {											// @1 例外発生時
			e.printStackTrace();										// @1 StackTraceをコンソールに表示
		}																// @1
		closeDB();														// @1 MySQLの接続を切断
		return	res;													// @1
	}																	// @1
																		// @1
	//// @1 全てのfacility_idを取得するメソッド
	public	ArrayList<String>	getFacilityId() {						// @1
		ArrayList<String> facilityId	= new ArrayList<String>();		// @1 全てのfacilityIDを入れるリストを作成
		connectDB();													// @1 MySQLに接続
		try {															// @1
																		// @1 facilityテーブルの全データを取得するSQL文
			String		sql = "SELECT * FROM db_reservation.facility ORDER BY facility_id DESC;";	// @1 
			ResultSet	rs	= sqlStmt.executeQuery( sql);				// @1 SQL文を送信し，テーブルデータを取得
			while( rs.next()) {											// @1 取得したレコードがなくなるまで繰り返す
				facilityId.add( rs.getString( "facility_id"));			// @1 取り出したレコードのfacility_idをリストに加える
			}															// @1
		} catch( Exception e) {											// @1 例外発生時
			e.printStackTrace();										// @1 StackTraceをコンソールに表示
		}																// @1
		closeDB();														// @1 MySQLを切断
		return	facilityId;												// @1 全てのfacility_idの入ったListを返す
	}																	// @1
	
	//// @2 新規予約ボタン押下時の処理を行うメソッド
	public	String	makeReservation( MainFrame frame) {								// @2
		String	res = "";															// @2 結果を入れる戻り値変数を初期化（Nullを結果）
																					// @2
		if( flagLogin) {															// @2 ログイン済みの場合
			// @2 新規予約画面生成
			ReservationDialog	rd = new ReservationDialog( frame, this);			// @2
																					// @2
			// @2 新規予約画面を表示
			rd.setVisible( true);													// @2 新規予約画面を表示（ここで制御がrdインスタンスに移る）
			if( rd.canceled) {														// @2 新規予約操作をキャンセルしたとき
				return	res;														// @2 新規予約終了
			}																		// @2
			// @2 新規予約操作を正常実行したとき
			// @2 新規予約画面から年月日を取得
			String	ryear_str	= rd.tfYear.getText();								// @2 入力された年情報をテキストで取得
			String	rmonth_str	= rd.tfMonth.getText();								// @2 選択された月情報をテキストで取得
			String	rday_str	= rd.tfDay.getText();								// @2 選択された日情報をテキストで取得
			// @2 月と日が一桁だったら，前に0を付加
			if( rmonth_str.length() == 1) {											// @2 月の文字数が1桁の時
				rmonth_str = "0" + rmonth_str;										// @2 　月の先頭に"0"を付加
			}																		// @2
			if( rday_str.length() == 1) {											// @2 日の文字数が1桁の時
				rday_str = "0" + rday_str;											// @2 　日の先頭に"0"を付加
			}																		// @2
																					// @2
			// @2 入力された日付が正しいか，以下2点をチェック
			// @2   入力された文字が半角数字になっているか．
			// @2   日付として成立している値か
			try {																	// @2
				DateFormat	df = new SimpleDateFormat( "yyyy-MM-dd");				// @2 日付のフォーマットを定義
				df.setLenient( false);												// @2 日付フォーマットのチェックを厳格化
				// @2 入力された日付を文字列に変換したものと，SimpleDateFormatに当てはめて同じ値になるかをチェック
				String	inData = ryear_str + "-" + rmonth_str + "-" + rday_str;		// @2 入力日付を文字列形式でyyyy-MM-dd形式に合成
				String	convData = df.format( df.parse( inData));					// @2 入力日付をSimpleDateFormat形式に変換
				if( !inData.equals( convData)) {									// @2 2つの文字列が等しくない時．
					res	= "日付の書式を修正して下さい。（年：西暦4桁、月：1～12、日：1～31（各月末日まで））";	// @2 エラー文を設定し，新規予約終了（UI仕様書3.1.3に準拠）
					return	res;													// @2
				}																	// @2
			} catch( ParseException p) {											// @2 年月日の文字が誤っていてSimpleDateFormatに変換不可の時
				res = "日付の値を修正して下さい。";									// @2 数字以外，入力されていないことを想定したエラー処理
				return	res;														// @2
			}																		// @2
																					// @2
			// @2 入力された開始日が現時点より後であるかのチェック
			Calendar	dateReservation = Calendar.getInstance();					// @2 
			// @2 入力された予約日付及び現在の日付をCalendarクラスの情報として持つ
			dateReservation.set( Integer.parseInt( ryear_str), Integer.parseInt( rmonth_str)-1, Integer.parseInt( rday_str));	//@2
			Calendar	dateNow = Calendar.getInstance();							// @2 現在日時を取得
																					// @2
			// @2 翌日以降の予約の時
			if( dateReservation.after( dateNow)) {									// @2
				// @2 新規予約画面から教室名,利用開始時刻，終了時刻を取得
				String	facility	= rd.choiceFacility.getSelectedItem();			// @2
				String	st			= rd.startHour.getSelectedItem() + ":" + rd.startMinute.getSelectedItem() + ":00";	// @2
				String	et			= rd.endHour.getSelectedItem() + ":" + rd.endMinute.getSelectedItem() + ":00";		// @2
																					// @2
				// @2 開始時刻と終了時刻が同じ時
				if( st.compareTo( et) >= 0) {										// @2
					res	= "開始時刻と終了時刻が同じか終了時刻の方が早くなっています。";// @2
				} else {															// @2
					// @2 開始時刻と終了時刻は同じではない時
					try{															// @2
						// @2 選択されている時間が利用可能時間の範囲か
						int	limit[][] = getAvailableTime( facility);				// @2 選択教室の利用可能な開始時刻と終了時刻を取得
						String	limitString[][] = {{ "", ""},{ "", ""}};			// @2 　開始時分，終了時分を文字列で持つための変数定義
						for( int i = 0; i<2; i++) {									// @2
							for( int j=0; j<2; j++) {								// @2
								limitString[i][j] = String.valueOf(limit[i][j]);	// @2 　開始時分，終了時分を文字列に変換
								if( limitString[i][j].length() ==1) {				// @2 　開始時分，終了時分が1桁なら先頭に0を付加
									limitString[i][j] = "0" + limitString[i][j];	// @2
								}													// @2
							}														// @2
						}															// @2
						String	startLimit	= limitString[0][0] + ":" + limitString[0][1] + ":00";	// @2 利用可能開始時分を文字列に合成
						String	endLimit	= limitString[1][0] + ":" + limitString[1][1] + ":00";	// @2 利用可能終了時分を文字列に合成
						// @2 入力された利用開始・終了時間が教室の利用可能開始時前もしくは利用可能終了時後の時
						if( startLimit.compareTo( st) > 0 || endLimit.compareTo( et) < 0) {			// @2
							res = "利用可能時間外です。";								// @2
						// @2 開始時間及び終了時間が利用可能な範囲の時
						} else {													// @2
							// @2 指定された時間で予約可能かどうかのチェック
							connectDB();											// @2 MySQLに接続
							// @2 月日が1桁なら前に0を付ける
							if( rmonth_str.length() == 1) {							// @2
								rmonth_str = "0" + rmonth_str;						// @2
							}														// @2
							if( rday_str.length() == 1) {							// @2
								rday_str = "0" + rday_str;							// @2
							}														// @2
							// @2 reservationテーブルより，新規予約日の予約情報を取得する
							String	rdate = ryear_str + "-" + rmonth_str + "-" + rday_str;			// @2
							// @2 指定教室の新規予約日の予約情報を取得するクエリ作成
							String	sql = "SELECT * FROM db_reservation.reservation WHERE facility_id = '" + facility + "' AND day = '" + rdate + "';";	// @2
							System.out.println( sql);				// @@@@ デバッグ用SQLをコンソールに表示
							ResultSet	rs = sqlStmt.executeQuery( sql);			// @2 
							// @2 検索結果に対して時間の重なりをチェック
							boolean	ng = false;										// @2 結果の初期値をチェックOKに設定
							// @2 取得したタプルを1件ずつチェック
							while( rs.next()) {										// @2
								// @2 タプルの開始時刻，終了時刻をそれぞれstartとendに設定
								String	start	= rs.getString("start_time");		// @2
								String	end		= rs.getString("end_time");			// @2
								// @2 予約済みの開始時刻が新規予約の開始時刻以前で，新規予約の開始時刻が予約済みの終了時刻以前か
								// @2 新規予約の開始時刻が予約済みの開始時刻以前で，予約済みの開始時刻が新規予約の終了時刻以前ならば
								// @2 重複ありと判定
								if(( start.compareTo( st) <= 0 && st.compareTo( end) <= 0) ||	// @2
								   ( st.compareTo( start) <= 0 && start.compareTo( et) <= 0)) {	// @2
									ng = true;										// @2
									break;											// @2
								}													// @2
							}														// @2

							// @2 予約済みと重なりがない場合
							if( !ng) {												// @2
								Calendar	justNow = Calendar.getInstance();		// @2 予約した日時を取得
								SimpleDateFormat	resDate = new SimpleDateFormat( "yyyy-MM-dd HH:mm:ss");//@2 予約した日時のフォーマットを定義
								String	now = resDate.format( justNow.getTime());	// @2 予約した日時（現在日時）データを取得
																					// @2
								// @2 予約情報をreservatonテーブルに登録する
								sql = "INSERT INTO db_reservation.reservation( facility_id, user_id, date, day, start_time, end_time) VALUES( '"
										+ facility + "','" + reservationUserID + "','" + now + "','" + rdate + "','" + st + "','" + et + "');";
								System.out.println( sql);				// @@@@2 デバッグ用SQLをコンソールに表示
								sqlStmt.executeUpdate( sql);						// @2 SQL文をMySQLに投げる
																					// @2 予約完了表示作成
								res = rdate + " " + st.substring( 0, 5) + "～" + et.substring( 0, 5) + " " + facility + "教室を予約しました。";// @2
							// @2 登録されている予約情報と重なりがある場合
							} else {												// @2
								res = "既にある予約に重なっています。";				// @2
							}														// @2
						}															// @2
					// @2 途中で予期しない例外が発生した場合
					} catch( Exception e) {											// @2
						res = "予期しないエラーが発生しました。";					// @2
						e.printStackTrace();										// @2 StackTraceをコンソールに表示
					}																// @2
					closeDB();														// @2 MySQLとの接続を切る
				}																	// @2
			// @2 予約日が当日かそれより前だった場合
			} else {																// @2
				res = "予約日が無効です。";											// @2
			}																		// @2
		// @2 未ログイン状態の場合
		} else {																	// @2
			res = "ログインして下さい。";											// @2
		}																			// @2
		return res;																	// @2
	}																				// @2
	
	//// @2 指定教室の利用可能開始・終了時間を取得する
	//// @2	（戻り値：abailableTime[][]={{ 開始時, 開始分}, { 終了時, 終了分}}
	public	int[][] getAvailableTime( String facility) {							// @2
		int [][] abailableTime = {{ 0, 0}, { 0, 0}};								// @2 開始時・終了時をこの配列に入れて呼び元に返す
		connectDB();																// @2 MySQLに接続
		try {																		// @2
			String		sql = "SELECT * FROM db_reservation.facility WHERE facility_id = " + facility + ";";	// @2
			ResultSet	rs	= sqlStmt.executeQuery( sql);							// @2 選択された教室IDのタプルを取得
			while( rs.next()) {														// @2 タプルが無くなるまで繰り返す
				String	timeData = rs.getString( "open_time");						// @2 タプルのopen_timeを取得
				abailableTime[0][0] = Integer.parseInt( timeData.substring( 0, 2));	// @2 open_timeの「時」を整数型に変換
				abailableTime[0][1] = Integer.parseInt( timeData.substring( 3, 5));	// @2 open_timeの「分」を整数型に変換
				timeData = rs.getString( "close_time");								// @2 タプルのclose_timeを取得
				abailableTime[1][0] = Integer.parseInt( timeData.substring( 0, 2));	// @2 close_timeの「時」を整数型に変換
				abailableTime[1][1] = Integer.parseInt( timeData.substring( 3, 5));	// @2 close_timeの「分」を整数型に変換
			}																		// @2
		} catch( Exception e) {														// @2 該当するレコードがない，「時」や「分」を変換出来ないなど
			e.printStackTrace();													// @2 StackTraceをコンソールに表示
		}																			// @2
		return	abailableTime;														// @2 open_time,close_timeの「時」を返す（エラーなら{0,0}が返る
	}
	//// @3 ログイン状態に関わらず、指定教室・指定日付の予約状況を取得するメソッド
	public String getReservationStatus(String facility_id, String year, String month, String day) {
		String res = "";
		
		// 未入力チェック（UI仕様書4.3.7.4：予約状況確認失敗時の文言は1種類のみ規定）
		if (year.isEmpty() || month.isEmpty() || day.isEmpty()) {
			return "日付の値を正しく入力して下さい（半角数字）。";
		}

		// 月と日が一桁だったら、前に0を付加する
		if (month.length() == 1) {
			month = "0" + month;
		}
		if (day.length() == 1) {
			day = "0" + day;
		}

		// 日付の妥当性チェック
		try {
			DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
			df.setLenient(false);
			String inData = year + "-" + month + "-" + day;
			String convData = df.format(df.parse(inData));
			if (!inData.equals(convData)) {
				return "日付の値を正しく入力して下さい（半角数字）。";
			}
		} catch (ParseException p) {
			return "日付の値を正しく入力して下さい（半角数字）。";
		}

		String rdate = year + "-" + month + "-" + day;

		connectDB();
		try {
			// 対象教室・対象日の予約を取得するSQL（開始時刻の早い順に並べる）
			String sql = "SELECT start_time, end_time FROM db_reservation.reservation "
					   + "WHERE facility_id = '" + facility_id + "' AND day = '" + rdate + "' ORDER BY start_time;";
			System.out.println(sql); // デバッグ用に出力
			ResultSet rs = sqlStmt.executeQuery(sql);

			boolean hasReservation = false;
			res = "【" + facility_id + "教室】 " + rdate + " の予約状況\n";
			res += "----------------------------------------\n";

			while (rs.next()) {
				hasReservation = true;
				String start = rs.getString("start_time");
				String end = rs.getString("end_time");
				// 秒数は不要なので削って表示
				res += "  " + start.substring(0, 5) + " ～ " + end.substring(0, 5) + "\n";
			}

			if (!hasReservation) {
				res += "  予約はありません。\n";
			}
			res += "----------------------------------------";
			
		} catch (Exception e) {
			e.printStackTrace();
			res = "予期しないエラーが発生しました。";		// UI仕様書3.1.3：予期しないエラー時の共通文言に統一
		}
		closeDB();

		return res;
	}
	/// @4 ログインユーザの予約状況を取得するメソッド
	public String getSelfReservationStatus() {
		String res = "";

		// 未ログイン時
		if( !flagLogin ) {
			return "ログインして下さい。";
		}

		connectDB();

		try {
			// @4 検索当日以降(day >= 今日)の自分の予約のみ取得する（過去の予約は表示しない）
			String sql =
				"SELECT facility_id, day, start_time, end_time "
				+ "FROM db_reservation.reservation "
				+ "WHERE user_id = '" + reservationUserID + "' "
				+ "AND day >= CURDATE() "
				+ "ORDER BY day, start_time;";

			ResultSet rs = sqlStmt.executeQuery( sql );

			boolean hasReservation = false;

			while( rs.next() ) {
				hasReservation = true;

				String rday = rs.getString("day");
				String year = rday.substring(0, 4);
				String month = rday.substring(5, 7);
				String date = rday.substring(8, 10);

				res += year + "年"
					+ month + "月"
					+ date + "日 "
					+ rs.getString("start_time").substring(0,5)
					+ "～"
					+ rs.getString("end_time").substring(0,5)
					+ " "
					+ rs.getString("facility_id")
					+ "教室\n";
			}

			if( !hasReservation ) {
				res = "予約なし";
			}

		} catch( Exception e ) {
			e.printStackTrace();
			res = "予期しないエラーが発生しました。";		// UI仕様書3.1.3：予期しないエラー時の共通文言に統一
		}

		closeDB();

		return res;
	}

	//// @5 予約変更ボタン押下時の処理（変更・削除管理の司令塔）
	public String manageReservation(MainFrame frame) {
		// @5 未ログインならメッセージを返して終了
		if (!flagLogin) {
			return "ログインして下さい。";							// 既存機能（新規予約等）と同一文言
		}
		// @5 変更・削除対象（翌日以降）の予約のうち最も早い予約の年月を取得
		String[] earliest = getEarliestReservationMonth();
		// @5 対象の予約が1件もない場合はダイアログを開かずメッセージを返す
		if (earliest == null) {
			return "予約はありません。";
		}
		// @5 予約リストダイアログを生成（最古予約の年月を初期値として渡す）
		ReservationManageDialog rmd = new ReservationManageDialog(frame, this, earliest[0], earliest[1]);
		rmd.setBounds(100, 100, 500, 400);						// 位置とサイズ
		rmd.setResizable(false);								// サイズ固定
		rmd.setModalityType(Dialog.ModalityType.APPLICATION_MODAL);	// 他Window操作禁止
		// @5 表示（ここで制御がダイアログに移り、閉じるまで戻らない）
		rmd.setVisible(true);

		// @5 ダイアログ側で行われた変更/削除の結果メッセージを返す
		return rmd.resultMessage;
	}

	//// @5 ログインユーザの翌日以降の予約のうち最も早い予約の年月を取得する
	//// 戻り値：String[]{年(4桁), 月(2桁)}　対象の予約がない場合はnull
	public String[] getEarliestReservationMonth() {
		String[] earliest = null;										// @5 対象予約なしをnullで表す

		connectDB();
		try {
			// @5 翌日以降(day > 今日)の自分の予約から最も早い利用日を取得
			String sql =
				"SELECT MIN(day) AS min_day FROM db_reservation.reservation "
			  + "WHERE user_id = BINARY '" + reservationUserID + "' "
			  + "AND day > CURDATE();";
			System.out.println(sql);									// @@@@ デバッグ用SQL表示
			ResultSet rs = sqlStmt.executeQuery(sql);
			if (rs.next()) {
				String minDay = rs.getString("min_day");				// @5 予約が無い場合MIN()はNULLを返す
				if (minDay != null) {
					// @5 "yyyy-MM-dd"形式から年と月を切り出す
					earliest = new String[] { minDay.substring(0, 4), minDay.substring(5, 7) };
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		closeDB();

		return earliest;
	}

	//// @5 指定年月のログインユーザの予約一覧を取得する
	//// 戻り値：各予約を String[]{reservation_id, facility_id, day, start_time, end_time} で保持したリスト
	public ArrayList<String[]> getMyReservationList(String year, String month) {
		ArrayList<String[]> list = new ArrayList<String[]>();

		// @5 入力が数値でなければ空リストを返す（メッセージ表示はダイアログ側）
		int y, m;
		try {
			y = Integer.parseInt(year.trim());
			m = Integer.parseInt(month.trim());
		} catch (NumberFormatException e) {
			return list;
		}

		connectDB();
		try {
			// @5 利用日(day)が指定年月に一致する自分の予約を取得（reservation_idを必ず含める）
			// @5 変更・削除の対象は翌日以降の予約のみのため、当日以前(day <= 今日)は除外する
			String sql =
				"SELECT reservation_id, facility_id, day, start_time, end_time "
			  + "FROM db_reservation.reservation "
			  + "WHERE user_id = BINARY '" + reservationUserID + "' "
			  + "AND YEAR(day) = " + y + " AND MONTH(day) = " + m + " "
			  + "AND day > CURDATE() "
			  + "ORDER BY day, start_time;";
			System.out.println(sql);							// @@@@ デバッグ用SQL表示
			ResultSet rs = sqlStmt.executeQuery(sql);
			while (rs.next()) {
				list.add(new String[] {
					rs.getString("reservation_id"),
					rs.getString("facility_id"),
					rs.getString("day"),
					rs.getString("start_time"),
					rs.getString("end_time")
				});
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		closeDB();

		return list;
	}

	//// @5 指定教室・指定日の予約済み時間帯を取得する（指定した予約IDのものは除く）
	//// 戻り値：各予約済み時間帯を int[]{開始（0時からの経過分）, 終了（同）} で保持したリスト
	public ArrayList<int[]> getReservationTimes(String facility, String rdate, String excludeId) {
		ArrayList<int[]> times = new ArrayList<int[]>();

		connectDB();
		try {
			// @5 指定教室・指定日の予約を取得（変更対象自身のreservation_idは除外）
			String sql = "SELECT start_time, end_time FROM db_reservation.reservation "
					   + "WHERE facility_id = '" + facility + "' AND day = '" + rdate + "' "
					   + "AND reservation_id <> " + excludeId + ";";
			System.out.println(sql);							// @@@@ デバッグ用SQL表示
			ResultSet rs = sqlStmt.executeQuery(sql);
			while (rs.next()) {
				String st = rs.getString("start_time");			// "HH:MM:SS"形式
				String et = rs.getString("end_time");
				times.add(new int[] {
					Integer.parseInt(st.substring(0, 2)) * 60 + Integer.parseInt(st.substring(3, 5)),
					Integer.parseInt(et.substring(0, 2)) * 60 + Integer.parseInt(et.substring(3, 5))
				});
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		closeDB();

		return times;
	}

	//// @5 予約変更処理
	public String updateReservation(Frame frame, String[] target) {
		String res = "";

		// @5 予約変更ダイアログを対象予約の値で開く（target={id,facility,day,start,end}）
		// @5 　日付は前日・翌日ボタンで翌日以降のみ選択可，時刻は＋－ボタンで15分／1時間単位に変更する方式のため，
		// @5 　日付書式・翌日以降・開始終了逆転・利用可能時間外のチェックはダイアログ側の操作制限で担保される
		ReservationEditDialog red = new ReservationEditDialog(frame, this, target);
		red.setVisible(true);
		if (red.canceled) {
			return res;								// 変更キャンセル
		}

		// 変更ダイアログから変更後の教室・日付・時刻を取得
		String facility	= red.getFacility();
		String rdate	= red.getDateStr();
		String st		= red.getStartTime();
		String et		= red.getEndTime();

		try {
			connectDB();
			// ★重複チェック（自分自身のreservation_idは除外）
			String sql = "SELECT * FROM db_reservation.reservation "
					   + "WHERE facility_id = '" + facility + "' AND day = '" + rdate + "' "
					   + "AND reservation_id <> " + target[0] + ";";
			System.out.println(sql);
			ResultSet rs = sqlStmt.executeQuery(sql);
			boolean ng = false;
			while (rs.next()) {
				String start = rs.getString("start_time");
				String end   = rs.getString("end_time");
				if ((start.compareTo(st) <= 0 && st.compareTo(end) <= 0) ||
				    (st.compareTo(start) <= 0 && start.compareTo(et) <= 0)) {
					ng = true;
					break;
				}
			}
			if (!ng) {
				// UPDATE 実行
				sql = "UPDATE db_reservation.reservation SET "
					+ "facility_id = '" + facility + "', day = '" + rdate + "', "
					+ "start_time = '" + st + "', end_time = '" + et + "' "
					+ "WHERE reservation_id = " + target[0] + ";";
				System.out.println(sql);
				sqlStmt.executeUpdate(sql);
				// UI仕様書3.1.3：日付は「YYYY年MM月DD日」形式で表示する（削除完了メッセージと統一）
				String uy = rdate.substring(0, 4);
				String um = rdate.substring(5, 7);
				String ud = rdate.substring(8, 10);
				res = uy + "年" + um + "月" + ud + "日 "
					+ st.substring(0, 5) + "～" + et.substring(0, 5) + " " + facility + "教室に予約変更しました。";
			} else {
				res = "既にある予約に重なっています。";
			}
		} catch (Exception e) {
			res = "予期しないエラーが発生しました。";
			e.printStackTrace();
		}
		closeDB();

		return res;
	}

	//// @5 予約削除処理
	public String deleteReservation(String[] target) {
		// target = {id, facility, day(yyyy-mm-dd), start(HH:mm:ss), end(HH:mm:ss)}
		String res;
		connectDB();
		try {
			String sql = "DELETE FROM db_reservation.reservation "
					   + "WHERE reservation_id = " + target[0] + ";";
			System.out.println(sql);
			sqlStmt.executeUpdate(sql);

			// 削除後はDBから取得できないため target の値でメッセージ生成（v5.1形式）
			String y = target[2].substring(0, 4);
			String m = target[2].substring(5, 7);
			String d = target[2].substring(8, 10);
			res = y + "年" + m + "月" + d + "日 "
				+ target[3].substring(0, 5) + "～" + target[4].substring(0, 5)
				+ " " + target[1] + "教室を削除しました。";
		} catch (Exception e) {
			res = "予期しないエラーが発生しました。";
			e.printStackTrace();
		}
		closeDB();
		return res;
	}
}
