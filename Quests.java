public class Quests {
    public static final int T_KILL = 1, T_KILLMAP = 2, T_LEVEL = 3, T_COOP = 4, T_REPORT = 5,
            T_TOWER = 6, T_ARENA = 7, T_COLLECT = 8, T_BUILD = 9, T_ALLMAP = 10;
    public static final int G_HOA = 0, G_GVCN = 1, G_HT = 2, G_BAN = 3, G_CS = 4, G_NURSE = 5, G_VILL = 6, G_CHIEF = 7, G_SMITH = 8;
    public static final String[] GNAME = {"Hoa", "GVCN", "Hiệu trưởng", "Bạn học", "Cảnh sát", "Y tá", "Dân làng", "Trưởng thôn", "Thợ rèn"};

    // {người giao, loại, a, b, cấpMin, stMin, stMax, vàng(giảm ~1/3), exp, đồ, mảnh, sốMảnh, thuốc}
    public static final int[][] Q = {
        {7, 2, 2, 7, 1, 2, 4, 20, 80, 0, 0, 0, 1},
        {7, 2, 3, 8, 4, 2, 4, 33, 150, 0, 0, 0, 1},
        {7, 2, 4, 10, 7, 2, 4, 53, 260, 4, 0, 0, 2},
        {7, 2, 1, 10, 9, 2, 4, 67, 380, 0, 0, 0, 2},
        {7, 2, 7, 10, 11, 2, 4, 80, 520, 14, 0, 0, 2},
        {7, 2, 8, 10, 13, 2, 4, 93, 700, 0, 0, 0, 2},
        {7, 2, 9, 10, 15, 2, 4, 107, 900, 17, 0, 0, 3},
        {7, 2, 10, 12, 18, 2, 4, 133, 1200, 0, 0, 0, 3},
        {7, 2, 11, 12, 21, 2, 4, 160, 1600, 0, 9, 2, 3},
        {7, 2, 12, 12, 24, 2, 4, 187, 2000, 0, 0, 0, 3},
        {7, 2, 13, 12, 27, 2, 4, 213, 2600, 0, 10, 2, 4},
        {7, 2, 14, 14, 30, 2, 4, 240, 3200, 0, 0, 0, 4},
        {7, 2, 15, 14, 32, 2, 4, 267, 3800, 0, 11, 2, 4},
        {7, 2, 16, 14, 34, 2, 4, 300, 4500, 0, 0, 0, 4},
        // 14: chuỗi phòng thủ toàn quốc + Lv hiện tại + 15
        {7, 10, 15, 1, 1, 2, 4, 500, 2500, 0, 0, 0, 5},
        // 15: nhiệm vụ cuối - vào Hang Yêu Vương diệt Yêu Vương
        {7, 5, 1, 0, 1, 4, 10, 1000, 5000, 0, 0, 0, 8},
        // 16: Báo cáo hiệu trưởng (đặt cuối)
        {7, 5, 0, 0, 1, 2, 2, 0, 0, 0, 0, 0, 0},
        // Thợ rèn
        {8, 1, 0, 10, 6, 2, 4, 27, 100, 0, 9, 3, 0},
        {8, 2, 14, 12, 14, 2, 4, 33, 300, 0, 19, 4, 0},
        {8, 1, 0, 15, 16, 2, 4, 40, 400, 0, 20, 4, 0},
        {8, 2, 13, 12, 20, 2, 4, 50, 600, 0, 10, 4, 0},
        {8, 2, 15, 15, 24, 2, 4, 60, 900, 0, 11, 4, 0},
        {8, 2, 16, 15, 28, 2, 4, 67, 1200, 0, 21, 4, 0},
        {8, 1, 0, 30, 30, 2, 4, 100, 1500, 0, 21, 5, 0},
        // Đánh chung (tăng tần suất & số trận)
        {3, 4, 4, 6, 3, 2, 4, 27, 140, 0, 0, 0, 1},
        {0, 4, 1, 6, 2, 2, 2, 27, 140, 0, 0, 0, 1},
        {1, 4, 2, 7, 6, 2, 4, 40, 220, 0, 0, 0, 1},
        {2, 4, 3, 7, 8, 2, 4, 50, 280, 0, 0, 0, 1},
        {4, 4, 5, 7, 5, 2, 4, 40, 220, 0, 0, 0, 1},
        {6, 4, 1, 8, 5, 2, 4, 50, 260, 0, 0, 0, 2},
        {6, 4, 4, 8, 10, 2, 4, 60, 340, 0, 0, 0, 2},
        // Nhặt đồ / xây dựng / sửa chữa hạ tầng (mini-game)
        {5, 8, 1, 4, 5, 2, 4, 20, 120, 0, 0, 0, 3},
        {6, 9, 0, 1, 3, 2, 4, 50, 180, 0, 0, 0, 2},
        {7, 9, 1, 1, 6, 2, 4, 65, 240, 0, 0, 0, 2},
        {8, 9, 2, 1, 10, 2, 4, 80, 320, 0, 0, 0, 2},
        {6, 2, 9, 8, 12, 2, 4, 67, 300, 13, 0, 0, 0},
        {3, 2, 1, 6, 8, 2, 4, 40, 200, 3, 0, 0, 0},
        {4, 2, 7, 8, 12, 2, 4, 73, 350, 6, 0, 0, 0},
        {6, 6, 5, 0, 15, 2, 4, 100, 400, 0, 0, 0, 2},
        {4, 7, 0, 3, 20, 2, 4, 133, 600, 0, 9, 3, 0},
        {5, 3, 15, 0, 5, 2, 2, 33, 0, 0, 0, 0, 5}
    };
    public static final int N = Q.length;

    public static final String[] TITLE = {
        "Bãi luyện tập", "Con đê", "Rừng rậm", "Trường học", "Đồn cảnh sát", "Trạm y tế", "Siêu thị",
        "Nghĩa địa", "Đầm lầy", "Khu chợ", "Nhà máy bỏ hoang", "Hầm mỏ", "Bờ biển", "Núi tuyết",
        "Phòng thủ toàn quốc", "Chinh phạt Hang Yêu Vương", "Báo cáo hiệu trưởng",
        "Sắt vụn", "Mảnh khiên", "Mảnh áo choàng", "Phế liệu nhà máy", "Vỏ sò quý", "Tinh thể băng", "Gom vật liệu",
        "Cùng luyện Bạn học", "Cùng luyện Hoa", "Cùng luyện GVCN", "Cùng luyện H.Trưởng", "Cùng luyện Cảnh sát",
        "Cặp bài trùng Hoa", "Cặp bài trùng Bạn học",
        "Thu gom thuốc", "Xây tường làng (Xếp gạch)", "Sửa cổng làng (Phím lượt)", "Đốt lò rèn (Đúng nhịp)",
        "Hàng siêu thị", "Bạn học nhờ vả", "Tuần tra đồn cảnh sát", "Thử sức Tháp", "Đấu trường", "Ôn luyện"
    };

    public static final String[] REASON = {
        "Quái dạt vào bãi tập làm học viên không thể ra sân.",
        "Đê sông bị nứt, quái rình rập phá hoại mùa màng.",
        "Rừng rậm dày đặc yêu khí, đoàn tiếp tế bị kẹt.",
        "Hành lang trường xuất hiện quái lạc lối.",
        "Đồn cảnh sát thiếu người canh gác vòng ngoài.",
        "Trạm y tế cần dọn sạch ổ dịch quanh khu vực.",
        "Quái chiếm lối vào siêu thị, thiếu lương thực.",
        "Nghĩa địa động mồ, dân làng không dám đi ngang.",
        "Đầm lầy sinh quái độc đe dọa nguồn nước.",
        "Chợ phiên tê liệt vì quái quấy phá.",
        "Nhà máy bỏ hoang phát ra tiếng gầm lạ.",
        "Hầm mỏ sập lối phụ, quái chui lên.",
        "Tàu cá không thể cập bến vì hải quái.",
        "Bão tuyết kéo theo bầy quái xuống núi.",
        "Quái tấn công đồng loạt khắp nơi khi mọi người dồn lực.",
        "Mọi người đã tiến vào Hang Yêu Vương quyết chiến.",
        "Hiệu trưởng cần nắm tiến độ rèn luyện của em.",
        "Lò rèn thiếu sắt vụn để tôi luyện vũ khí.",
        "Cần mảnh khiên từ hầm mỏ để gia cố giáp.",
        "Cần mảnh vải ma thuật để khâu áo choàng.",
        "Cần phế liệu nhà máy cho dự án chế tạo.",
        "Vỏ sò quý hiếm dùng làm lõi trang bị.",
        "Tinh thể băng giữ nhiệt cho giáp cấp cao.",
        "Kho vật liệu đang cạn kiệt trước đại chiến.",
        "Bạn học muốn rèn phối hợp đội hình thực chiến.",
        "Hoa muốn kiểm tra nhịp đánh đôi với cậu.",
        "GVCN cần kèm thêm bài tập phối hợp.",
        "Hiệu trưởng muốn thị phạm chiến thuật nhóm.",
        "Cảnh sát cần hỗ trợ truy quét quy mô lớn.",
        "Đội tuần tra liên quân cần thêm trận cọ xát.",
        "Cần duy trì thế trận phối hợp ở vùng nguy hiểm.",
        "Kho y tế thiếu thuốc cấp cứu cho thương binh.",
        "Tường bao làng sụp đổ sau đợt công kích.",
        "Cổng chính kẹt cơ cấu khóa cần sửa khẩn.",
        "Lò rèn nguội lạnh, cần canh nhịp nung thép.",
        "Quái phá kho hàng siêu thị.",
        "Bạn học cần dọn đường quanh trường.",
        "Cần rà soát an ninh quanh đồn.",
        "Cần kiểm chứng giới hạn sức mạnh ở Tháp.",
        "Đấu trường mở giải thử thách tân binh.",
        "Cần nâng thể lực cơ bản trước khi đi xa."
    };

    public static final String[] DESC = REASON;
}
