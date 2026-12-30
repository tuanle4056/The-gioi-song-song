/**
 * Dữ liệu nhiệm vụ. Mỗi hàng Q: {người giao, loại, a, b, cấpMin, stMin, stMax, vàng, exp, đồ, mảnhĐồ, sốMảnh, thuốc}
 *  loại: 1 diệt quái bất kỳ (b con) | 2 diệt quái ở bản đồ a (b con) | 3 đạt cấp a
 *        4 cùng luyện: nhân vật a đi cùng b trận (ẩn: nhân vật phụ x2 EXP)
 *        5 báo cáo (do truyện) | 6 Tháp thử thách đến tầng a | 7 Đấu trường thắng b trận
 */
public class Quests {
    public static final int T_KILL = 1, T_KILLMAP = 2, T_LEVEL = 3, T_COOP = 4, T_REPORT = 5, T_TOWER = 6, T_ARENA = 7;
    public static final int G_HOA = 0, G_GVCN = 1, G_HT = 2, G_BAN = 3, G_CS = 4, G_NURSE = 5, G_VILL = 6, G_CHIEF = 7, G_SMITH = 8;
    public static final String[] GNAME = {"Hoa", "GVCN", "Hiệu trưởng", "Bạn học", "Cảnh sát", "Y tá", "Dân làng", "Trưởng thôn", "Thợ rèn"};

    public static final int[][] Q = {
        // ---- Trưởng thôn: nhiệm vụ theo từng bản đồ ----
        {7, 2, 2, 5, 1, 2, 4, 40, 80, 0, 0, 0, 1},
        {7, 2, 3, 6, 4, 2, 4, 66, 150, 0, 0, 0, 1},
        {7, 2, 4, 8, 7, 2, 4, 106, 260, 4, 0, 0, 2},
        {7, 2, 1, 8, 9, 2, 4, 133, 380, 0, 0, 0, 2},
        {7, 2, 7, 8, 11, 2, 4, 160, 520, 14, 0, 0, 2},
        {7, 2, 8, 8, 13, 2, 4, 186, 700, 0, 0, 0, 2},
        {7, 2, 9, 8, 15, 2, 4, 213, 900, 17, 0, 0, 3},
        {7, 2, 10, 10, 18, 2, 4, 266, 1200, 0, 0, 0, 3},
        {7, 2, 11, 10, 21, 2, 4, 320, 1600, 0, 9, 2, 3},
        {7, 2, 12, 10, 24, 2, 4, 373, 2000, 0, 0, 0, 3},
        {7, 2, 13, 10, 27, 2, 4, 426, 2600, 0, 10, 2, 4},
        {7, 2, 14, 12, 30, 2, 4, 480, 3200, 0, 0, 0, 4},
        {7, 2, 15, 12, 32, 2, 4, 533, 3800, 0, 11, 2, 4},
        {7, 2, 16, 12, 34, 2, 4, 600, 4500, 0, 0, 0, 4},
        // ---- Trưởng thôn: nhiệm vụ chính ----
        {7, 5, 0, 0, 20, 2, 2, 1000, 0, 0, 0, 0, 5},      // 14: đạt Lv35
        {7, 5, 0, 0, 1, 2, 2, 0, 0, 0, 0, 0, 0},            // 15: báo cáo Hiệu trưởng ở sân trường
        {7, 5, 0, 0, 0, 4, 4, 2000, 0, 0, 0, 0, 8},        // 16: đạt Lv45, vào Cổng Hang
        // ---- Thợ rèn: nhiệm vụ lấy mảnh ghép ----
        {8, 1, 0, 10, 6, 2, 4, 53, 100, 0, 9, 3, 0},
        {8, 2, 14, 12, 14, 2, 4, 66, 300, 0, 19, 4, 0},
        {8, 1, 0, 15, 16, 2, 4, 80, 400, 0, 20, 4, 0},
        {8, 2, 13, 12, 20, 2, 4, 100, 600, 0, 10, 4, 0},
        {8, 2, 15, 15, 24, 2, 4, 120, 900, 0, 11, 4, 0},
        {8, 2, 16, 15, 28, 2, 4, 133, 1200, 0, 21, 4, 0},
        {8, 1, 0, 30, 30, 2, 4, 200, 1500, 0, 21, 5, 0},
        // ---- Nhiệm vụ phụ ----
        {3, 4, 4, 6, 3, 2, 4, 53, 100, 0, 0, 0, 1},         // 24: Bạn học đi cùng 6 trận
        {0, 4, 1, 6, 2, 2, 2, 53, 100, 0, 0, 0, 1},         // 25: Hoa đi cùng 6 trận (trước khi Hoa hy sinh)
        {1, 4, 2, 8, 6, 2, 4, 80, 160, 0, 0, 0, 1},
        {2, 4, 3, 8, 8, 2, 4, 100, 200, 0, 0, 0, 1},
        {4, 4, 5, 8, 5, 2, 4, 80, 160, 0, 0, 0, 1},
        {5, 2, 8, 6, 5, 2, 4, 40, 120, 0, 0, 0, 3},         // 29: Y tá - trạm y tế
        {6, 1, 0, 12, 3, 2, 4, 100, 150, 0, 0, 0, 2},
        {6, 2, 9, 8, 12, 2, 4, 133, 300, 13, 0, 0, 0},
        {3, 2, 1, 6, 8, 2, 4, 80, 200, 3, 0, 0, 0},
        {4, 2, 7, 8, 12, 2, 4, 146, 350, 6, 0, 0, 0},
        {6, 6, 5, 0, 15, 2, 4, 200, 400, 0, 0, 0, 2},       // 34: Tháp thử thách tầng 5
        {4, 7, 0, 3, 20, 2, 4, 266, 600, 0, 9, 3, 0},       // 35: Đấu trường thắng 3 trận
        {5, 3, 15, 0, 5, 2, 2, 66, 0, 0, 0, 0, 5},          // 36: Y tá - rèn luyện thêm 2 cấp
        {6, 6, 10, 0, 0, 2, 9, 200, 600, 0, 0, 0, 2},
        {6, 6, 20, 0, 0, 2, 9, 400, 1200, 0, 0, 0, 2},
        {6, 6, 30, 0, 0, 2, 9, 600, 1800, 0, 0, 0, 2},
        {6, 6, 40, 0, 0, 2, 9, 800, 2400, 0, 0, 0, 2},
        // ---- Đánh chung thêm (41..55) ----
        {0, 4, 1, 8, 3, 2, 2, 120, 300, 0, 0, 0, 1},
        {0, 4, 1, 10, 3, 2, 2, 180, 550, 0, 0, 0, 2},
        {0, 4, 1, 12, 3, 2, 2, 240, 800, 0, 0, 0, 3},
        {1, 4, 2, 8, 3, 2, 4, 120, 300, 0, 0, 0, 1},
        {1, 4, 2, 10, 3, 2, 4, 180, 550, 0, 0, 0, 2},
        {1, 4, 2, 12, 3, 2, 4, 240, 800, 0, 0, 0, 3},
        {2, 4, 3, 8, 3, 2, 4, 120, 300, 0, 0, 0, 1},
        {2, 4, 3, 10, 3, 2, 4, 180, 550, 0, 0, 0, 2},
        {2, 4, 3, 12, 3, 2, 4, 240, 800, 0, 0, 0, 3},
        {3, 4, 4, 8, 3, 2, 4, 120, 300, 0, 0, 0, 1},
        {3, 4, 4, 10, 3, 2, 4, 180, 550, 0, 0, 0, 2},
        {3, 4, 4, 12, 3, 2, 4, 240, 800, 0, 0, 0, 3},
        {4, 4, 5, 8, 3, 2, 4, 120, 300, 0, 0, 0, 1},
        {4, 4, 5, 10, 3, 2, 4, 180, 550, 0, 0, 0, 2},
        {4, 4, 5, 12, 3, 2, 4, 240, 800, 0, 0, 0, 3}
    };
    public static final int N = Q.length;

    /** Thứ tự giao việc: mỗi lúc chỉ có một nhiệm vụ. */
    public static final int[] ORDER = {0, 17, 25, 26, 24, 27, 28, 29, 30, 34, 1, 18, 41, 44, 32, 47, 33, 36, 31, 2, 37, 19, 42, 45, 50, 48, 35, 3, 20, 43, 38, 46, 51, 49, 53, 4, 21, 52, 54, 5, 22, 39, 55, 6, 23, 7, 8, 9, 10, 11, 12, 13, 40};

    /** Lời cảm ơn khi trả nhiệm vụ, theo người giao. */
    public static final String[] THANKS = {
        "Cảm ơn cậu nhé, đi cùng cậu tớ yên tâm lắm. Cái này cho cậu!",
        "Em làm rất tốt, thầy tự hào về em. Nhận lấy phần thưởng đi.",
        "Thầy thay mặt cả trường cảm ơn em. Đây là chút quà.",
        "Đỉnh quá! Không có cậu tớ chẳng biết xoay sao. Của cậu đây.",
        "Vất vả cho cháu rồi. Khu này yên hơn hẳn, cầm lấy nhé.",
        "Cảm ơn em, mọi người đỡ lo nhiều rồi. Chị gửi em cái này.",
        "Ơn cậu quá! Nhà chẳng có gì nhiều, cậu nhận cho tôi vui.",
        "Cháu đã giúp làng một việc lớn. Ta có phần thưởng cho cháu.",
        "Tốt lắm! Bác không để cháu về tay không đâu."};

    public static final String[] STORY = {
        "Đám trẻ ra bãi tập bị quái đuổi chạy tán loạn.~Có em nào bị thương không ạ?~May là chưa. Cháu dẹp bãi tập giúp ta.~Cháu đi ngay ạ.",
        "Đêm qua con đê bị cào sạt một đoạn.~Vỡ đê thì ngập cả làng mất!~Phải, hãy đuổi lũ quái khỏi đê.~Cháu sẽ canh cả con đê.",
        "Tiều phu vào rừng rậm mà không dám ra.~Họ kẹt trong đó lâu chưa ạ?~Từ sáng. Cháu mở đường cho họ.~Cháu vào rừng đây.",
        "Trường học có tiếng gầm trong lớp bỏ trống.~Đó là trường của cháu mà!~Vì thế ta tin cháu nhất.~Cháu không để chúng phá trường.",
        "Đồn cảnh sát gọi điện cầu cứu rồi mất liên lạc.~Cả cảnh sát cũng không trụ nổi ạ?~Họ quá ít người. Cháu tới tiếp ứng.~Vâng, cháu đi liền.",
        "Trạm y tế bị vây, người bệnh không sơ tán được.~Không thể chậm trễ rồi.~Cháu giải vây giúp ta.~Cứ giao cho cháu.",
        "Siêu thị là kho gạo cuối cùng, quái đang phá.~Mất kho là cả làng đói.~Giữ lấy lương thực nhé cháu.~Cháu giữ được ạ.",
        "Nghĩa địa tổ tiên bị quái đào xới.~Chúng quá đáng thật!~Trả lại sự yên nghỉ cho các cụ.~Cháu xin làm ngay.",
        "Đầm lầy bốc khói độc, cá chết trắng.~Do quái làm ạ?~Ta nghĩ vậy. Cháu đi xem và diệt chúng.~Cháu sẽ cẩn thận.",
        "Phiên chợ bỏ không vì bà con sợ quái.~Bà con sống bằng gì đây ạ?~Cháu dọn chợ để họ buôn bán lại.~Vâng ạ.",
        "Nhà máy bỏ hoang đêm nào cũng sáng đèn đỏ.~Có kẻ tụ tập trong đó sao?~Vào xem, gặp quái thì diệt.~Cháu rõ rồi.",
        "Thợ mỏ nghe tiếng đục từ hầm đã đóng.~Lạ quá, hầm bỏ lâu rồi mà.~Đừng để thứ đó chui lên.~Cháu xuống ngay.",
        "Thuyền cá không dám cập bờ biển.~Ngư dân còn ngoài khơi ạ?~Phải. Cháu dọn sạch bờ cho họ.~Cháu sẽ nhanh.",
        "Núi tuyết lở liên tục, dưới chân núi là xóm nhỏ.~Quái gây lở núi ạ?~Đúng thế. Cháu ngăn chúng lại.~Cháu sẽ lên núi.",
        "Yêu vương ngày một mạnh, sức cháu chưa đủ.~Cháu phải làm gì ạ?~Rèn đến Lv35 rồi ta bàn tiếp.~Cháu quyết đạt được.",
        "Hiệu trưởng nhắn muốn gặp cháu.~Thầy có chuyện gấp ạ?~Cháu ra sân trường báo cáo thầy.~Cháu đi đây.",
        "Cổng Hang yêu vương đã lộ diện.~Đến lúc rồi sao ạ?~Quét sạch quái khắp nơi rồi mới qua cổng.~Cháu hiểu.",
        "Bác muốn rèn đồ mới mà kho hết sắt.~Quái hay nhặt sắt vụn phải không bác?~Đúng, hạ chúng rồi mang về.~Cháu gom ngay.",
        "Khiên của dân canh làng vỡ cả rồi.~Vậy họ đỡ bằng gì ạ?~Ra hầm mỏ lấy mảnh khiên cho bác.~Vâng bác.",
        "Trời trở lạnh, lính gác cần áo choàng.~Cháu giúp được gì ạ?~Kiếm vải giáp từ lũ quái.~Để cháu lo.",
        "Máy móc trong nhà máy còn thép tốt.~Nhưng quái chiếm chỗ đó rồi.~Nên bác mới nhờ cháu.~Cháu nhận ạ.",
        "Bác cần vỏ sò cứng để khảm găng tay.~Loại ở bờ biển ạ?~Phải, quái ngoài đó tha đi nhiều.~Cháu đi lấy.",
        "Tinh thể băng giúp tôi thép không nứt.~Trên núi tuyết mới có đúng không ạ?~Đúng. Đi nhớ mặc ấm.~Vâng ạ.",
        "Bác định rèn một bộ giáp để đời.~Cần nhiều vật liệu lắm nhỉ bác?~Rất nhiều. Cháu gom giúp bác.~Cháu sẽ gom đủ.",
        "Tớ cứ run mỗi khi gặp quái.~Ai lúc đầu chẳng thế.~Cho tớ đi cùng cậu tập nhé?~Đi luôn, sát cánh nào!",
        "Tớ không muốn chỉ đứng nhìn cậu chiến đấu.~Nguy hiểm lắm Hoa.~Nên mình phải đi cùng nhau.~Ừ, tớ sẽ che cho cậu.",
        "Thầy muốn xem em đã tiến bộ tới đâu.~Thầy đánh cùng em ạ?~Đúng, thầy trò ta đi vài trận.~Em sẵn sàng.",
        "Có những thế võ sách vở không dạy được.~Thầy chỉ cho em nhé.~Vừa đánh vừa học. Đi với thầy.~Vâng thưa thầy.",
        "Khu chú tuần thiếu người, quái lại đông.~Đồng đội chú đâu ạ?~Bị thương cả. Cháu đi tuần cùng chú.~Cháu đi với chú.",
        "Trạm sắp hết thuốc, lối lấy thuốc bị quái chặn.~Người bệnh còn đông không chị?~Đông lắm. Em mở lối giúp chị.~Em đi ngay.",
        "Quái mò vào làng phá vườn mỗi đêm.~Bác có sao không ạ?~Không, nhưng cháu dọn chúng giúp bác.~Cháu dọn cho sạch.",
        "Quái tràn vào siêu thị, bác không mua được gì cho con.~Cả siêu thị đều bị chiếm ạ?~Ừ. Cháu đến siêu thị đuổi chúng giúp bác.~Cháu đi siêu thị ngay ạ.",
        "Tớ bỏ quên cặp ở trường lúc chạy quái.~Quái còn ở trường không?~Còn đầy! Dẹp quái ở trường giúp tớ.~Được, tớ đến trường ngay.",
        "Quái đang vây đồn, anh em không ra tuần được.~Đồn không đủ quân ạ?~Không. Cháu đến đồn cảnh sát dẹp chúng giúp chú.~Cháu đến đồn ngay.",
        "Tháp thử thách mới là nơi đo bản lĩnh.~Cháu muốn thử ạ.~Leo đến tầng 5 rồi về đây.~Cháu sẽ leo tới.",
        "Đấu trường sẽ rèn phản xạ cho cháu.~Đấu với ai ạ?~Ai cũng được, thắng đủ 3 trận.~Cháu vào đấu đây.",
        "Em đánh nhiều mà nền tảng chưa vững.~Em nên làm gì ạ?~Rèn thêm 2 cấp nữa cho chị yên tâm.~Em nghe chị.",
        "Tháp cổ lại rung chuyển, tầng 10 có tiếng gầm.~Cháu lên xem được không ạ?~Leo tới tầng 10 rồi về báo bác.~Cháu sẽ leo tới.",
        "Tháp cổ lại rung chuyển, tầng 20 có tiếng gầm.~Cháu lên xem được không ạ?~Leo tới tầng 20 rồi về báo bác.~Cháu sẽ leo tới.",
        "Tháp cổ lại rung chuyển, tầng 30 có tiếng gầm.~Cháu lên xem được không ạ?~Leo tới tầng 30 rồi về báo bác.~Cháu sẽ leo tới.",
        "Tháp cổ lại rung chuyển, tầng 40 có tiếng gầm.~Cháu lên xem được không ạ?~Leo tới tầng 40 rồi về báo bác.~Cháu sẽ leo tới.",
        "Tớ vừa nghĩ ra cách đỡ đòn mới, thử cùng tớ nhé?~Được, cậu muốn tập ở đâu?~Đâu có quái thì mình tới đó.~Đi thôi, tớ yểm trợ cậu.",
        "Dạo này cậu khác hẳn, không còn run nữa.~Vì có người tin tớ mà.~Vậy cho tớ xem cậu tiến bộ tới đâu.~Đứng cạnh tớ rồi sẽ thấy.",
        "Nếu một ngày tớ không đỡ nổi nữa thì sao?~Lúc đó đến lượt tớ chắn cho cậu.~Hứa đấy nhé. Giờ tập tiếp nào.~Tớ hứa.",
        "Lớp mình chỉ còn em dám ra trận. Để thầy kèm thêm.~Em sợ làm thầy vướng tay.~Trò giỏi là thầy vui. Đi nào.~Vâng thưa thầy.",
        "Em hay lao lên quá sớm, phải học cách chờ.~Chờ đến lúc nào ạ?~Đánh cùng thầy rồi em sẽ tự hiểu.~Em xin theo thầy.",
        "Đây là bài kiểm tra cuối của thầy dành cho em.~Đề bài là gì ạ?~Bảo vệ được người đứng cạnh mình.~Em sẽ làm được.",
        "Thầy già rồi nhưng vẫn muốn góp một tay.~Thầy đi đường xa được không ạ?~Đừng coi thường thầy. Ta đi thôi.~Em đi trước mở đường.",
        "Sức mạnh trong em lớn hơn em tưởng.~Em vẫn chưa điều khiển được nó.~Thầy sẽ quan sát em qua vài trận.~Em sẽ cố hết sức.",
        "Ngôi trường cần một người kế tục ý chí bảo vệ.~Thầy nói em ạ?~Cứ chiến đấu bên thầy rồi trả lời.~Vâng, em sẵn sàng.",
        "Ê, hôm trước cậu bỏ tớ đi đánh một mình đấy!~Xin lỗi, tại gấp quá.~Đền bằng cách dẫn tớ đi vài trận đi.~Được, đi luôn.",
        "Tớ luyện được chiêu mới rồi, ngầu lắm.~Ngầu hay là chỉ hô to?~Ra trận rồi biết ai hơn ai!~Thua thì bao chè nhé.",
        "Mẹ tớ bảo đi với cậu là yên tâm.~Cô nói quá rồi.~Đừng khiêm tốn, sát cánh tiếp nào.~Ừ, cùng về an toàn.",
        "Ca đêm nay chú cần một người nhanh mắt.~Cháu đi được ạ.~Bám sát chú, không tự ý xông lên.~Cháu rõ.",
        "Có tin quái tụ thành bầy quanh đường lớn.~Mình chặn chúng trước khi vào làng chứ ạ?~Đúng. Chú cháu ta đi quét một vòng.~Cháu sẵn sàng.",
        "Cháu đánh chắc tay hơn nhiều lính mới của chú.~Chú dạy cháu thêm đi ạ.~Vừa tuần vừa dạy. Đi thôi.~Vâng ạ."
    };

    public static final String[] TITLE = {
        "Bãi luyện tập", "Con đê", "Rừng rậm", "Trường học", "Đồn cảnh sát", "Trạm y tế", "Siêu thị",
        "Nghĩa địa", "Đầm lầy", "Khu chợ", "Nhà máy bỏ hoang", "Hầm mỏ", "Bờ biển", "Núi tuyết",
        "Báo cáo tập luyện", "Báo cáo hiệu trưởng", "Quét sạch quái vật",
        "Sắt vụn", "Mảnh khiên", "Mảnh áo choàng", "Phế liệu nhà máy", "Vỏ sò quý", "Tinh thể băng", "Gom vật liệu",
        "Cùng luyện với Bạn học", "Cùng luyện với Hoa", "Cùng luyện với GVCN", "Cùng luyện với Hiệu trưởng", "Cùng luyện với Cảnh sát",
        "Thuốc cho trạm y tế", "Dọn dẹp làng", "Hàng siêu thị", "Bạn học nhờ vả", "Tuần tra đồn cảnh sát",
        "Thử sức ở Tháp", "Đấu trường", "Rèn luyện cùng y tá","Tháp thử thách tầng 10", "Tháp thử thách tầng 20", "Tháp thử thách tầng 30", "Tháp thử thách tầng 40",
        "Sát cánh cùng Hoa 1", "Sát cánh cùng Hoa 2", "Sát cánh cùng Hoa 3", "Sát cánh cùng GVCN 1", "Sát cánh cùng GVCN 2", "Sát cánh cùng GVCN 3", "Sát cánh cùng Hiệu trưởng 1", "Sát cánh cùng Hiệu trưởng 2", "Sát cánh cùng Hiệu trưởng 3", "Sát cánh cùng Bạn học 1", "Sát cánh cùng Bạn học 2", "Sát cánh cùng Bạn học 3", "Sát cánh cùng Cảnh sát 1", "Sát cánh cùng Cảnh sát 2", "Sát cánh cùng Cảnh sát 3"};

    public static final String[] DESC = {
        "Thắng các trận đánh quái ở Bãi luyện tập.", "Thắng các trận đánh quái ở Con đê.", "Thắng các trận đánh quái ở Rừng rậm.", "Thắng các trận đánh quái ở Trường học.",
        "Thắng các trận đánh quái ở Đồn cảnh sát.", "Thắng các trận đánh quái ở Trạm y tế.", "Thắng các trận đánh quái ở Siêu thị.", "Thắng các trận đánh quái ở Nghĩa địa.",
        "Thắng các trận đánh quái ở Đầm lầy.", "Thắng các trận đánh quái ở Khu chợ.", "Thắng các trận đánh quái ở Nhà máy bỏ hoang.", "Thắng các trận đánh quái ở Hầm mỏ.",
        "Thắng các trận đánh quái ở Bờ biển.", "Thắng các trận đánh quái ở Núi tuyết.",
        "Trưởng thôn muốn nghe cháu báo cáo việc tập luyện.",
        "Đến sân trường gặp Hiệu trưởng, báo cáo tình hình luyện tập.",
        "Đạt cấp yêu cầu và thắng 3 trận ở mỗi vùng, rồi báo Trưởng thôn.",
        "Thắng các trận đánh quái bất kỳ để lấy sắt vụn (thưởng mảnh Kiếm).",
        "Thắng các trận đánh quái ở Hầm mỏ (thưởng mảnh Khiên).",
        "Thắng các trận đánh quái bất kỳ (thưởng mảnh Áo choàng).",
        "Thắng các trận đánh quái ở Nhà máy (thưởng mảnh Súng).",
        "Thắng các trận đánh quái ở Bờ biển (thưởng mảnh Găng tay vô cực).",
        "Thắng các trận đánh quái ở Núi tuyết (thưởng mảnh Giáp Iron Man).",
        "Thắng thật nhiều trận (thưởng mảnh Giáp Iron Man).",
        "Bạn học đi cùng bạn đánh quái.",
        "Hoa đi cùng bạn đánh quái.",
        "GVCN đi cùng bạn đánh quái.",
        "Hiệu trưởng đi cùng bạn đánh quái.",
        "Cảnh sát đi cùng bạn đánh quái.",
        "Thắng các trận đánh quái ở Trạm y tế để lấy thuốc.", "Thắng các trận đánh quái bất kỳ cho làng yên ổn.",
        "Thắng các trận đánh quái ở Siêu thị.", "Thắng các trận đánh quái ở Trường học giúp tôi.", "Thắng các trận đánh quái ở Đồn cảnh sát.",
        "Lên đến tầng 5 của Tháp thử thách.", "Thắng các trận ở Đấu trường.",
        "Rèn luyện thêm 2 cấp rồi báo lại chị.","Lên đến tầng 10 của Tháp thử thách.", "Lên đến tầng 20 của Tháp thử thách.", "Lên đến tầng 30 của Tháp thử thách.", "Lên đến tầng 40 của Tháp thử thách.",
        "Hoa đi cùng bạn đánh quái.", "Hoa đi cùng bạn đánh quái.", "Hoa đi cùng bạn đánh quái.", "GVCN đi cùng bạn đánh quái.", "GVCN đi cùng bạn đánh quái.", "GVCN đi cùng bạn đánh quái.", "Hiệu trưởng đi cùng bạn đánh quái.", "Hiệu trưởng đi cùng bạn đánh quái.", "Hiệu trưởng đi cùng bạn đánh quái.", "Bạn học đi cùng bạn đánh quái.", "Bạn học đi cùng bạn đánh quái.", "Bạn học đi cùng bạn đánh quái.", "Cảnh sát đi cùng bạn đánh quái.", "Cảnh sát đi cùng bạn đánh quái.", "Cảnh sát đi cùng bạn đánh quái."};
}
