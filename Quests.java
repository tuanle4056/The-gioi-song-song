/**
 * Dữ liệu nhiệm vụ. Mỗi hàng Q: {người giao, loại, a, b, cấpMin, stMin, stMax, vàng, exp, đồ, mảnhĐồ, sốMảnh, thuốc}
 *  loại: 1 diệt quái bất kỳ (b con) | 2 diệt quái ở bản đồ a (b con) | 3 đạt cấp a
 *        4 cùng luyện: nhân vật a đi cùng b trận (nhân vật phụ nhận gấp đôi EXP)
 *        5 báo cáo (do truyện) | 6 Tháp thử thách đến tầng a | 7 Đấu trường thắng b trận
 */
public class Quests {
    public static final int T_KILL = 1, T_KILLMAP = 2, T_LEVEL = 3, T_COOP = 4, T_REPORT = 5, T_TOWER = 6, T_ARENA = 7;
    public static final int G_HOA = 0, G_GVCN = 1, G_HT = 2, G_BAN = 3, G_CS = 4, G_NURSE = 5, G_VILL = 6, G_CHIEF = 7, G_SMITH = 8;
    public static final String[] GNAME = {"Hoa", "GVCN", "Hiệu trưởng", "Bạn học", "Cảnh sát", "Y tá", "Dân làng", "Trưởng thôn", "Thợ rèn"};

    public static final int[][] Q = {
        // ---- Trưởng thôn: nhiệm vụ theo từng bản đồ ----
        {7, 2, 2, 5, 1, 2, 4, 60, 80, 0, 0, 0, 1},
        {7, 2, 3, 6, 4, 2, 4, 100, 150, 0, 0, 0, 1},
        {7, 2, 4, 8, 7, 2, 4, 160, 260, 4, 0, 0, 2},
        {7, 2, 1, 8, 9, 2, 4, 200, 380, 0, 0, 0, 2},
        {7, 2, 7, 8, 11, 2, 4, 240, 520, 14, 0, 0, 2},
        {7, 2, 8, 8, 13, 2, 4, 280, 700, 0, 0, 0, 2},
        {7, 2, 9, 8, 15, 2, 4, 320, 900, 17, 0, 0, 3},
        {7, 2, 10, 10, 18, 2, 4, 400, 1200, 0, 0, 0, 3},
        {7, 2, 11, 10, 21, 2, 4, 480, 1600, 0, 9, 2, 3},
        {7, 2, 12, 10, 24, 2, 4, 560, 2000, 0, 0, 0, 3},
        {7, 2, 13, 10, 27, 2, 4, 640, 2600, 0, 10, 2, 4},
        {7, 2, 14, 12, 30, 2, 4, 720, 3200, 0, 0, 0, 4},
        {7, 2, 15, 12, 32, 2, 4, 800, 3800, 0, 11, 2, 4},
        {7, 2, 16, 12, 34, 2, 4, 900, 4500, 0, 0, 0, 4},
        // ---- Trưởng thôn: nhiệm vụ chính ----
        {7, 3, 35, 0, 20, 2, 2, 1500, 0, 0, 0, 0, 5},      // 14: đạt Lv35
        {7, 5, 0, 0, 1, 2, 2, 0, 0, 0, 0, 0, 0},            // 15: báo cáo Hiệu trưởng ở sân trường
        {7, 3, 45, 0, 1, 4, 4, 3000, 0, 0, 0, 0, 8},        // 16: đạt Lv45, vào Cổng Hang
        // ---- Thợ rèn: nhiệm vụ lấy mảnh ghép ----
        {8, 1, 0, 10, 6, 2, 4, 80, 100, 0, 9, 3, 0},
        {8, 2, 14, 12, 14, 2, 4, 100, 300, 0, 19, 4, 0},
        {8, 1, 0, 15, 16, 2, 4, 120, 400, 0, 20, 4, 0},
        {8, 2, 13, 12, 20, 2, 4, 150, 600, 0, 10, 4, 0},
        {8, 2, 15, 15, 24, 2, 4, 180, 900, 0, 11, 4, 0},
        {8, 2, 16, 15, 28, 2, 4, 200, 1200, 0, 21, 4, 0},
        {8, 1, 0, 30, 30, 2, 4, 300, 1500, 0, 21, 5, 0},
        // ---- Nhiệm vụ phụ ----
        {3, 4, 4, 3, 3, 2, 4, 80, 100, 0, 0, 0, 1},         // 24: Bạn học đi cùng 3 trận
        {0, 4, 1, 3, 2, 2, 2, 80, 100, 0, 0, 0, 1},         // 25: Hoa đi cùng 3 trận (trước khi Hoa hy sinh)
        {1, 4, 2, 4, 6, 2, 4, 120, 160, 0, 0, 0, 1},
        {2, 4, 3, 4, 8, 2, 4, 150, 200, 0, 0, 0, 1},
        {4, 4, 5, 4, 5, 2, 4, 120, 160, 0, 0, 0, 1},
        {5, 2, 8, 6, 5, 2, 4, 60, 120, 0, 0, 0, 3},         // 29: Y tá - trạm y tế
        {6, 1, 0, 12, 3, 2, 4, 150, 150, 0, 0, 0, 2},
        {6, 2, 9, 8, 12, 2, 4, 200, 300, 13, 0, 0, 0},
        {3, 2, 1, 6, 8, 2, 4, 120, 200, 3, 0, 0, 0},
        {4, 2, 7, 8, 12, 2, 4, 220, 350, 6, 0, 0, 0},
        {6, 6, 5, 0, 15, 2, 4, 300, 400, 0, 0, 0, 2},       // 34: Tháp thử thách tầng 5
        {4, 7, 0, 3, 20, 2, 4, 400, 600, 0, 9, 3, 0},       // 35: Đấu trường thắng 3 trận
        {5, 3, 15, 0, 5, 2, 2, 100, 0, 0, 0, 0, 5}          // 36: Y tá - ôn luyện đến Lv15
    };
    public static final int N = Q.length;

    public static final String[] TITLE = {
        "Bãi luyện tập", "Con đê", "Rừng rậm", "Trường học", "Đồn cảnh sát", "Trạm y tế", "Siêu thị",
        "Nghĩa địa", "Đầm lầy", "Khu chợ", "Nhà máy bỏ hoang", "Hầm mỏ", "Bờ biển", "Núi tuyết",
        "Rèn luyện đến Lv35", "Báo cáo hiệu trưởng", "Rèn luyện đến Lv45",
        "Sắt vụn", "Mảnh khiên", "Mảnh áo choàng", "Phế liệu nhà máy", "Vỏ sò quý", "Tinh thể băng", "Gom vật liệu",
        "Cùng luyện với Bạn học", "Cùng luyện với Hoa", "Cùng luyện với GVCN", "Cùng luyện với Hiệu trưởng", "Cùng luyện với Cảnh sát",
        "Thuốc cho trạm y tế", "Dọn dẹp làng", "Hàng siêu thị", "Bạn học nhờ vả", "Tuần tra đồn cảnh sát",
        "Thử sức ở Tháp", "Đấu trường", "Ôn luyện"};

    public static final String[] DESC = {
        "Diệt quái ở Bãi luyện tập.", "Diệt quái ở Con đê.", "Diệt quái ở Rừng rậm.", "Diệt quái ở Trường học.",
        "Diệt quái ở Đồn cảnh sát.", "Diệt quái ở Trạm y tế.", "Diệt quái ở Siêu thị.", "Diệt quái ở Nghĩa địa.",
        "Diệt quái ở Đầm lầy.", "Diệt quái ở Khu chợ.", "Diệt quái ở Nhà máy bỏ hoang.", "Diệt quái ở Hầm mỏ.",
        "Diệt quái ở Bờ biển.", "Diệt quái ở Núi tuyết.",
        "Hãy rèn luyện đến Lv35 rồi quay lại báo với tôi.",
        "Đến sân trường gặp Hiệu trưởng, báo cáo tình hình luyện tập.",
        "Hãy rèn luyện đến Lv45, rồi vào Cổng Hang.",
        "Diệt quái bất kỳ để lấy sắt vụn (thưởng mảnh Kiếm).",
        "Diệt quái ở Hầm mỏ (thưởng mảnh Khiên).",
        "Diệt quái bất kỳ (thưởng mảnh Áo choàng).",
        "Diệt quái ở Nhà máy (thưởng mảnh Súng).",
        "Diệt quái ở Bờ biển (thưởng mảnh Găng tay vô cực).",
        "Diệt quái ở Núi tuyết (thưởng mảnh Giáp Iron Man).",
        "Diệt thật nhiều quái (thưởng mảnh Giáp Iron Man).",
        "Bạn học đi cùng bạn đánh quái (Bạn học nhận gấp đôi EXP).",
        "Hoa đi cùng bạn đánh quái (Hoa nhận gấp đôi EXP).",
        "GVCN đi cùng bạn đánh quái (GVCN nhận gấp đôi EXP).",
        "Hiệu trưởng đi cùng bạn đánh quái (nhận gấp đôi EXP).",
        "Cảnh sát đi cùng bạn đánh quái (nhận gấp đôi EXP).",
        "Diệt quái ở Trạm y tế để lấy thuốc.", "Diệt quái bất kỳ cho làng yên ổn.",
        "Diệt quái ở Siêu thị.", "Diệt quái ở Trường học giúp tôi.", "Diệt quái ở Đồn cảnh sát.",
        "Lên đến tầng 5 của Tháp thử thách.", "Thắng các trận ở Đấu trường.",
        "Rèn luyện đến Lv15."};
}
