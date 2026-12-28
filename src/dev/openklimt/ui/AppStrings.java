package dev.openklimt.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class AppStrings {
    private static final String KEY_LANG = "app_lang";
    public static final String LANG_EN = "en";
    public static final String LANG_RU = "ru";
    public static final String LANG_SYSTEM = "system";
    public static final String LANG_UK = "uk";
    public static final String LANG_VI = "vi";
    private static final String PREFS_NAME = "openklimt_prefs";
    private static final Map<String, String[]> TABLE = new HashMap();

    static {
        put("Main", "Главная", "Trang chủ");
        put("Home", "Главная", "Trang chủ");
        put("About", "О приложении", "Giới thiệu");
        put("Settings", "Настройки", "Cài đặt");
        put("Logs", "Лог", "Nhật ký");
        put("Search settings & modules...", "Поиск настроек и модулей...", "Tìm cài đặt & mô-đun...");
        put("No matching settings", "Ничего не найдено", "Không tìm thấy kết quả");
        put("Quick Jump", "Быстрый переход", "Chuyển nhanh");
        put("Search History", "История поиска", "Lịch sử tìm kiếm");
        put("No search history yet", "История поиска пуста", "Chưa có lịch sử tìm kiếm");
        put("Search toggles, sliders & settings", "Поиск переключателей, ползунков и настроек", "Tìm công tắc, thanh trượt & cài đặt");
        put("Nothing searched yet", "Пока ничего не искали", "Chưa tìm kiếm gì");
        put("Active Toggles", "Активные переключатели", "Công tắc đang bật");
        put("No active toggles", "Нет активных переключателей", "Không có công tắc nào đang bật");
        put("Slider settings", "Настройки ползунка", "Cài đặt thanh trượt");
        put("Pull down to close the search", "Потяните вниз, чтобы закрыть поиск", "Kéo xuống để đóng tìm kiếm");
        put("Tip: Swipe up on the dockbar to open search", "Совет: потяните докбар вверх, чтобы открыть поиск", "Mẹo: Vuốt thanh dock lên để mở tìm kiếm");
        put("Camera", "Камера", "Máy ảnh");
        put("Full shotsteady, auto fps drop, zoom adjustment and some always active features.", "Полная стабилизация, авто-сброс FPS, настройка зума и всегда активные функции.", "Chống rung toàn phần, tự giảm FPS, tùy chỉnh thu phóng và các tính năng luôn bật.");
        put("Brightness (Sensor Adapter)", "Яркость (адаптер датчика)", "Độ sáng (Bộ điều hợp cảm biến)");
        put("Auto Brightness.", "Автояркость.", "Độ sáng tự động.");
        put("Action button", "Кнопка действия", "Nút tác vụ");
        put("Switches Action Button functionality to Power Button (Hold).", "Переключает кнопку действия на функцию кнопки питания (удержание).", "Chuyển chức năng Nút tác vụ sang Nút nguồn (Nhấn giữ).");
        put("Root access required", "Требуется Root-доступ", "Yêu cầu quyền Root");
        put("LSPosed access required", "Требуется доступ LSPosed", "Yêu cầu quyền LSPosed");
        put("Unsupported device: Xiaomi 15T Pro (klimt) required", "Неподдерживаемое устройство: требуется Xiaomi 15T Pro (klimt)", "Thiết bị không được hỗ trợ: yêu cầu Xiaomi 15T Pro (klimt)");
        put("Root access required to unlock Camera scope", "Для раздела Камеры требуется Root-доступ", "Cần quyền Root để mở khóa mục Máy ảnh");
        put("LSPosed access required to unlock Brightness scope", "Для раздела Яркости требуется LSPosed", "Cần quyền LSPosed để mở khóa mục Độ sáng");
        put("LSPosed access required to unlock Action button scope", "Для раздела Кнопки действия требуется LSPosed", "Cần quyền LSPosed để mở khóa mục Nút tác vụ");
        put("Audio", "Аудио", "Âm thanh");
        put("OReality sound effects and audio UI fixes.", "Исправление звуковых эффектов OReality и интерфейса аудио.", "Sửa lỗi hiệu ứng âm thanh OReality và giao diện âm thanh.");
        put("LSPosed access required to unlock Audio scope", "Для раздела Аудио требуется LSPosed", "Cần quyền LSPosed để mở khóa mục Âm thanh");
        put("Fix OReality Sound Effects", "Исправить звуковые эффекты OReality", "Sửa hiệu ứng âm thanh OReality");
        put("Unlocks Sound Effects selector and restores OReality mode cards by separating Spatial Audio from combined effect mode.", "Разблокирует выбор звуковых эффектов и возвращает карточки режимов OReality, отделяя Пространственное аудио от объединённого режима.", "Mở khóa mục chọn Hiệu ứng âm thanh và khôi phục các thẻ chế độ OReality bằng cách tách Âm thanh không gian khỏi chế độ kết hợp.");
        put("After enabling, open Sound Effects and select OReality to edit Smart, Realistic, Fidelity, and Custom EQ modes.", "После включения откройте «Звуковые эффекты» и выберите OReality, чтобы настроить режимы «Умный», «Реалистичный», «Точный» и «Эквалайзер».", "Sau khi bật, hãy mở Hiệu ứng âm thanh và chọn OReality để chỉnh sửa các chế độ Thông minh, Chân thực, Độ trung thực và Tùy chỉnh.");
        put("Open Sound Effects Settings", "Открыть настройки звуковых эффектов", "Mở cài đặt hiệu ứng âm thanh");
        put("Fix The Low Volume", "Фикс тихой громкости", "Sửa lỗi âm lượng thấp");
        put("Fix low volume being too loud", "Исправляет слишком громкий минимальный уровень звука", "Khắc phục âm lượng thấp bị quá to");
        put("Improve start vibration", "Улучшенная вибрация запуска", "Cải thiện rung khi bắt đầu");
        put("Plays three crisp, strong linear-motor thuds when an Action Button shortcut starts.", "Воспроизводит три чётких мощных импульса линейного вибромотора при запуске действия.", "Phát ba nhịp rung tuyến tính mạnh và sắc nét khi phím tác vụ bắt đầu chạy.");
        put("Only available for Xiaomi 15T Pro", "Доступно только для Xiaomi 15T Pro", "Chỉ khả dụng cho Xiaomi 15T Pro");
        put("The device is not klimt (Xiaomi 15T Pro), some features will be restricted", "Устройство не является klimt (Xiaomi 15T Pro), некоторые функции будут ограничены", "Thiết bị không phải là klimt (Xiaomi 15T Pro), một số tính năng sẽ bị hạn chế");
        put("A universal manager that was made for bug fixes, new features, and mostly for fun and testing.\n\nThis app is adapted for universal use across all devices with ColorOS 17 and higher. Originally it was made only for Xiaomi 15T Pro with ColorOS 17 port, so expect most of features to be buggy / unavailable.", "Универсальный менеджер, созданный для исправления багов, новых функций, а также ради интереса и тестов.\n\nЭто приложение адаптировано для универсального использования на всех устройствах с ColorOS 17 и выше. Изначально оно создавалось только для Xiaomi 15T Pro с портом ColorOS 17, поэтому ожидайте, что большинство функций могут работать с ошибками или быть недоступны.", "Trình quản lý đa năng được tạo ra để sửa lỗi, thêm tính năng mới và chủ yếu để thử nghiệm.\n\nỨng dụng này được điều chỉnh để sử dụng phổ quát trên mọi thiết bị chạy ColorOS 17 trở lên. Ban đầu ứng dụng chỉ được làm cho Xiaomi 15T Pro chạy bản port ColorOS 17, nên phần lớn tính năng có thể gặp lỗi hoặc không khả dụng.");
        put("Vibration", "Вибрация", "Rung");
        put("Other vibration stuff", "Прочая вибрация", "Rung khác");
        put("Linear-motor haptics for Action Button, sliders, charging, and fingerprint.", "Настройка тактильного отклика для кнопки действия, ползунков, зарядки и отпечатка.", "Phản hồi rung tuyến tính cho nút tác vụ, thanh trượt, sạc và vân tay.");
        put("LSPosed access required to unlock Vibration scope", "Для раздела Вибрации требуется LSPosed", "Cần quyền LSPosed để mở khóa mục Rung");
        put("QS brightness & torch sliders", "Ползунки яркости и фонарика", "Thanh trượt độ sáng & đèn pin");
        put("Adds subtle linear-motor detents while dragging Quick Settings brightness and torch sliders.", "Добавляет лёгкие тактильные щелчки при регулировке яркости и фонарика в шторке.", "Thêm các nấc rung nhẹ khi kéo thanh trượt độ sáng và đèn pin trong Cài đặt nhanh.");
        put("Charger plug-in pulse", "Импульс при подключении зарядки", "Nhịp rung khi cắm sạc");
        put("Plays a two-stage linear-motor pulse when connecting a charger.", "Воспроизводит двухфазный тактильный импульс при подключении зарядного устройства.", "Phát nhịp rung tuyến tính hai giai đoạn khi kết nối bộ sạc.");
        put("Fingerprint unlock & error", "Разблокировка и ошибка отпечатка", "Mở khóa & lỗi vân tay");
        put("Uses a crisp tick on unlock and two strong thuds on fingerprint error.", "Чёткий отклик при разблокировке и два мощных импульса при ошибке отпечатка.", "Rung gọn khi mở khóa và hai nhịp rung mạnh khi lỗi vân tay.");
        put("Camera haptics", "Вибрация в Камере", "Rung trong Máy ảnh");
        put("Restores shutter, zoom dial, mode switch, and slider haptics in Xiaomi Camera.", "Восстанавливает тактильный отклик кнопки затвора, кольца зума, переключения режимов и ползунков в Камере Xiaomi.", "Khôi phục phản hồi rung cho nút chụp, vòng thu phóng, chuyển chế độ và thanh trượt trong Máy ảnh Xiaomi.");
        put("Restart Vibration Scopes", "Перезапустить приложения Вибрации", "Khởi động lại phạm vi Rung");
        put("Vibration scopes restarted (System UI, Oplus Gesture, Camera)", "Приложения перезапущены (System UI, Oplus Gesture, Камера)", "Đã khởi động lại phạm vi rung (System UI, Oplus Gesture, Máy ảnh)");
        put("Cant check installed modules without root access", "Невозможно проверить модули без Root-доступа", "Không thể kiểm tra mô-đun khi chưa có quyền Root");
        put("Root access required to manage modules", "Для управления модулями требуется Root-доступ", "Cần quyền Root để quản lý mô-đun");
        put("Unable to open link", "Не удалось открыть ссылку", "Không thể mở liên kết");
        put("WebUI index.html not found", "Файл WebUI index.html не найден", "Không tìm thấy tệp WebUI index.html");
        put("If any of access didn't appear even after turning them on, try re-entering the app", "Если какой-либо из доступов не появился даже после включения, попробуйте перезайти в приложение", "Nếu quyền truy cập vẫn chưa hiển thị sau khi bật, hãy thử mở lại ứng dụng");
        put("Complete", "Завершить", "Hoàn tất");
        put("System Default", "Системный", "Mặc định hệ thống");
        put("Check Status", "Проверить статус", "Kiểm tra trạng thái");
        put("Task Manager", "Диспетчер Задач", "Trình quản lý tác vụ");
        put("You sure want to kill the app?", "Вы уверены, что хотите завершить приложение?", "Bạn có chắc muốn tắt ứng dụng này không?");
        put("No", "Нет", "Không");
        put("Yes", "Да", "Có");
        put("Battery & Load", "Батарея и нагрузка", "Pin & Tải hệ thống");
        put("Level", "Уровень", "Mức pin");
        put("CPU temperature", "Температура CPU", "Nhiệt độ CPU");
        put("Battery temperature", "Температура батареи", "Nhiệt độ pin");
        put("CPU usage", "Загрузка CPU", "Mức dùng CPU");
        put("RAM usage", "Использование RAM", "Mức dùng RAM");
        put("Current (kernel)", "Ток (ядро)", "Dòng điện (kernel)");
        put("Load average", "Load average", "Tải trung bình");
        put("Uptime", "Uptime", "Thời gian hoạt động");
        put("Last Applied", "Последнее применение", "Lần áp dụng cuối");
        put("Refresh", "Обновить", "Làm mới");
        put("Apply Now", "Применить сейчас", "Áp dụng ngay");
        put("OPLUS Audio Effects", "Аудио-эффекты OPLUS", "Hiệu ứng âm thanh OPLUS");
        put("Kills the retry loop of the AudioX service", "Гасит ретрай-цикл битого AudioX", "Ngắt vòng lặp thử lại của dịch vụ AudioX");
        put("Disable LE Audio", "LE Audio off", "Tắt LE Audio");
        put("Stops the BT stack from retrying missing hardware", "BT-стек не долбится в несуществующий модуль", "Ngăn Bluetooth gọi phần cứng không tồn tại");
        put("Battery / Background", "Батарея / фон", "Pin / Chạy nền");
        put("Disable BG Scanning", "Фоновое сканирование off", "Tắt quét nền");
        put("Wi-Fi & Bluetooth always-available scanning", "Wi-Fi/Bluetooth «scanning always available»", "Quét nền Wi-Fi & Bluetooth luôn sẵn sàng");
        put("Force Doze", "Форсировать doze", "Ép chế độ Doze");
        put("Enforce light and deep doze every boot", "Каждый бут включать light/deep doze", "Bắt buộc Doze nhẹ và sâu mỗi lần khởi động");
        put("Trim Doze Whitelist", "Чистить doze-whitelist", "Dọn danh sách trắng Doze");
        put("Removes OPLUS bloat & updaters from power exceptions", "Убирает OPLUS-апдейтеры из исключений", "Loại bỏ ứng dụng & cập nhật OPLUS khỏi ngoại lệ pin");
        put("Throttle Chatty Logs", "Троттлинг лог-тегов", "Giảm log gây ồn");
        put("Reduces spammy log tags (saves logd CPU)", "Приглушает болтливые теги (CPU logd)", "Tắt các thẻ log spam (ngăn logd ngốn CPU)");
        put("Extra Tweaks", "Дополнительно", "Tinh chỉnh bổ sung");
        put("Restricted Standby Bucket (space-separated package names)", "Restricted standby-bucket (пакеты через пробел)", "Restricted Standby Bucket (tên gói cách nhau bằng dấu cách)");
        put("Save", "Сохранить", "Lưu");
        put("Save & Apply", "Сохранить и применить", "Lưu & Áp dụng");
        put("Sort by CPU", "По CPU", "Theo CPU");
        put("Sort by RAM", "По RAM", "Theo RAM");
        put("Module Logs", "Лог модуля", "Nhật ký mô-đun");
        put("Clear", "Очистить", "Xóa");
        put("Saved! Will apply after reboot", "Сохранено! Применится после перезагрузки", "Đã lưu! Sẽ áp dụng sau khi khởi động lại");
        put("Applying tweaks…", "Применение твиков…", "Đang áp dụng tinh chỉnh…");
        put("LSPosed", "LSPosed", "LSPosed");
        put("Root", "Root", "Root");
        put("Modules", "Модули", "Mô-đun");
        put("Modules & Fixes", "Модули и фиксы", "Mô-đun & Bản vá");
        put("COS Tweaks", "COS Tweaks", "COS Tweaks");
        put("Original by: @x32db", "Оригинал: @x32db", "Bản gốc bởi: @x32db");
        put("Additional tweaks for ColorOS 17+.", "Дополнительные твики для ColorOS 17+.", "Các tinh chỉnh bổ sung cho ColorOS 17+.");
        put("Flashlight Module (KlimtTFix)", "Модуль фонарика (KlimtTFix)", "Mô-đun Đèn pin (KlimtTFix)");
        put("Flash a module to make Torch brightness work correctly!", "Установите модуль для корректной работы яркости фонарика!", "Cài đặt mô-đun để độ sáng đèn pin hoạt động chính xác!");
        put("Flash", "Установить", "Cài đặt");
        put("Install", "Установить", "Cài đặt");
        put("Update", "Обновить", "Cập nhật");
        put("Delete", "Удалить", "Xóa");
        put("Uninstall", "Удалить", "Gỡ cài đặt");
        put("Open", "Открыть", "Mở");
        put("Active", "Активен", "Đang bật");
        put("ACTIVE", "АКТИВЕН", "ĐANG BẬT");
        put("Inactive", "Неактивен", "Chưa bật");
        put("Installed", "Установлен", "Đã cài đặt");
        put("Not installed", "Не установлен", "Chưa cài đặt");
        put("Delete COS Tweaks?", "Удалить COS Tweaks?", "Xóa COS Tweaks?");
        put("Are you sure you want to delete the COS Tweaks module? This will remove it from system modules.", "Вы уверены, что хотите удалить модуль COS Tweaks? Он будет удалён из системных модулей.", "Bạn có chắc chắn muốn xóa mô-đun COS Tweaks? Thao tác này sẽ gỡ nó khỏi hệ thống.");
        put("Are you sure you want to delete the KlimtTFix module? This will remove it from system modules.", "Вы уверены, что хотите удалить модуль KlimtTFix? Он будет удалён из системных модулей.", "Bạn có chắc chắn muốn xóa mô-đun KlimtTFix? Thao tác này sẽ gỡ nó khỏi hệ thống.");
        put("Are you sure you want to delete the Ring Mode Vibration Sync module? This will remove it from system modules.", "Вы уверены, что хотите удалить модуль Ring Mode Vibration Sync? Он будет удалён из системных модулей.", "Bạn có chắc chắn muốn xóa mô-đun Đồng bộ rung chế độ chuông? Thao tác này sẽ gỡ nó khỏi hệ thống.");
        put("COS Tweaks was installed. Reboot your device to activate the module and open Tweaks settings.", "COS Tweaks установлен. Перезагрузите устройство для активации модуля и открытия настроек.", "Đã cài đặt COS Tweaks. Hãy khởi động lại thiết bị để kích hoạt mô-đun và mở cài đặt.");
        put("Lsposed: ", "LSPosed: ", "LSPosed: ");
        put("Root: ", "Root: ", "Root: ");
        put("active", "активен", "hoạt động");
        put("inactive", "неактивен", "không hoạt động");
        put("Reboot Required", "Требуется перезагрузка", "Yêu cầu khởi động lại");
        put("Reboot device now to apply changes?", "Перезагрузить устройство сейчас для применения изменений?", "Khởi động lại thiết bị ngay để áp dụng thay đổi?");
        put("Reboot", "Перезагрузить", "Khởi động lại");
        put("Cancel", "Отмена", "Hủy");
        put("Creators & Contributors", "Создатели и участники", "Tác giả & Người đóng góp");
        put("Creators: @kernelklimt", "Создатели: @kernelklimt", "Tác giả: @kernelklimt");
        put("Special thanks to", "Особая благодарность", "Lời cảm ơn đặc biệt");
        put("@x32db — WebUI & Tweaks Module Developer", "@x32db — разработчик WebUI и модуля твиков", "@x32db — Nhà phát triển WebUI & Mô-đun Tweak");
        put("Additional manager app for Xiaomi 15T Pro on ColorOS 17 Port. Basically it's mostly just fixes and more features.", "Дополнительный менеджер для Xiaomi 15T Pro на порте ColorOS 17. В основном это исправления багов и добавление всяких приколюх", "Ứng dụng quản lý bổ sung cho Xiaomi 15T Pro trên bản port ColorOS 17. Chủ yếu là các bản sửa lỗi và thêm nhiều tính năng mới.");
        put("Unsupported device (modules & fixes blocked)", "Неподдерживаемое устройство (модули и фиксы заблокированы)", "Thiết bị không được hỗ trợ (đã chặn mô-đun & bản vá)");
        put("Language and WebUI cache.", "Язык и кэш WebUI.", "Ngôn ngữ và bộ nhớ đệm WebUI.");
        put("Language", "Язык", "Ngôn ngữ");
        put("Choose app and WebUI language", "Выберите язык приложения и WebUI", "Chọn ngôn ngữ cho ứng dụng và WebUI");
        put("Clear WebUI Cache", "Очистить кэш WebUI", "Xóa bộ nhớ đệm WebUI");
        put("Clear cached files and reload WebUI", "Удалить кэшированные файлы и перезагрузить WebUI", "Xóa các tệp đệm và tải lại WebUI");
        put("Clear", "Очистить", "Xóa");
        put("WebUI cache cleared", "Кэш WebUI очищен", "Đã xóa bộ nhớ đệm WebUI");
        put("VIDEO STABILIZATION", "СТАБИЛИЗАЦИЯ ВИДЕО", "CHỐNG RUNG VIDEO");
        put("Unlock Full ShootSteady", "Разблокировать полный ShootSteady", "Mở khóa ShootSteady toàn phần");
        put("Enable ShootSteady (SuperEIS) & EIS in 1080p 60fps, 4K 30fps, and 4K 60fps (Video & Pro Video).", "Включить ShootSteady (SuperEIS) и EIS в 1080p 60fps, 4K 30fps и 4K 60fps (Видео и Про-видео).", "Bật ShootSteady (SuperEIS) & EIS ở 1080p 60fps, 4K 30fps và 4K 60fps (Video & Video Pro).");
        put("VIDEO CAPTURE", "ЗАПИСЬ ВИДЕО", "QUAY VIDEO");
        put("Turn Off Auto Framerate", "Отключить авто-FPS", "Tắt tự động giảm FPS");
        put("Disables automatic framerate drop in low light or heat, locking constant frame rate (e.g. steady 60 FPS).", "Отключает автоматическое снижение FPS при слабом освещении или нагреве, фиксируя постоянную частоту кадров.", "Tắt tự động hạ khung hình khi thiếu sáng hoặc nóng máy, giữ tốc độ khung hình ổn định.");
        put("PHOTO TELEPHOTO ZOOM", "ТЕЛЕФОТО ЗУМ (ФОТО)", "THU PHÓNG TELE (ẢNH)");
        put("Maximum Photo Zoom", "Макс. зум фото", "Thu phóng ảnh tối đa");
        put("Override default 100x maximum zoom in Photo mode (10x – 200x).", "Изменить стандартный лимит 100x зума в режиме Фото (10x – 200x).", "Thay đổi giới hạn thu phóng 100x mặc định ở chế độ Ảnh (10x – 200x).");
        put("Adjust Maximum Photo Zoom", "Настроить макс. зум фото", "Điều chỉnh thu phóng ảnh tối đa");
        put("VIDEO TELEPHOTO ZOOM", "ТЕЛЕФОТО ЗУМ (ВИДЕО)", "THU PHÓNG TELE (VIDEO)");
        put("Maximum Video Zoom", "Макс. зум видео", "Thu phóng video tối đa");
        put("Override default 15x maximum zoom in Video mode (15x – 125x).", "Изменить стандартный лимит 15x зума в режиме Видео (15x – 125x).", "Thay đổi giới hạn thu phóng 15x mặc định ở chế độ Video (15x – 125x).");
        put("Adjust Maximum Video Zoom", "Настроить макс. зум видео", "Điều chỉnh thu phóng video tối đa");
        put("IMAGE AND WATERMARKS", "ФОТО И ВОДЯНЫЕ ЗНАКИ", "HÌNH ẢNH & DẤU MỜ");
        put("Turn on Watermark", "Всегда включать водяной знак", "Luôn bật dấu mờ (Watermark)");
        put("Keep photo watermark always enabled and prevent it from turning off when closing the camera.", "Держать водяной знак всегда включённым и не сбрасывать при закрытии камеры.", "Luôn bật dấu mờ ảnh và không tự tắt khi đóng ứng dụng máy ảnh.");
        put("WATERMARK DEVICE MODEL", "МОДЕЛЬ НА ВОДЯНОМ ЗНАКЕ", "TÊN THIẾT BỊ TRÊN DẤU MỜ");
        put("Custom Watermark Device Model", "Своё название модели", "Tùy chỉnh tên thiết bị");
        put("Replaces 'PHONE' in the photo watermark with your chosen model name.", "Заменяет 'PHONE' на водяном знаке выбранным названием модели.", "Thay thế chữ 'PHONE' trên dấu mờ ảnh bằng tên mẫu máy bạn chọn.");
        put("Custom Model Text", "Текст модели", "Tên mẫu máy tùy chỉnh");
        put("CAMERA RECOVERY & WATCHDOG", "ВОССТАНОВЛЕНИЕ КАМЕРЫ", "KHÔI PHỤC & GIÁM SÁT MÁY ẢNH");
        put("Auto Stuck Detect", "Авто-определение зависания", "Tự động phát hiện treo");
        put("Continuous real-time background watchdog detects camera crashes, preview freezes, and launch errors, automatically running the unstuck routine.", "Фоновый мониторинг в реальном времени отслеживает сбои и зависания камеры и автоматически восстанавливает её работу.", "Trình giám sát thời gian thực phát hiện lỗi, đơ xem trước và tự động chạy quy trình khôi phục máy ảnh.");
        put("ALWAYS ACTIVE FEATURES", "ВСЕГДА АКТИВНЫЕ ФУНКЦИИ", "TÍNH NĂNG LUÔN BẬT");
        put("Using ShootSteady with ultrawide on 1080/60 makes video look like drunk lol", "Использование ShootSteady на ультраширике в 1080/60 делает видео пьяным лол", "Dùng ShootSteady với góc siêu rộng ở 1080/60 khiến video hơi lắc lol");
        put("Stabilization may not work correctly in pro mode", "Стабилизация может работать некорректно в Pro-режиме", "Chống rung có thể không hoạt động chính xác trong chế độ Pro");
        put("Restart Camera Scope", "Перезапустить камеру", "Khởi động lại Máy ảnh");
        put("Unstuck (if the camera got bugged)", "Сброс (если камера зависла)", "Sửa lỗi treo (nếu máy ảnh bị lỗi)");
        put("Camera scope restarted", "Процесс камеры перезапущен", "Đã khởi động lại tiến trình máy ảnh");
        put("Camera unstuck (reset to 1080p 60fps)", "Камера сброшена (1080p 60fps)", "Đã khôi phục máy ảnh (đặt lại 1080p 60fps)");
        put("Failed to unstuck camera (root required)", "Не удалось сбросить камеру (нужен Root)", "Không thể khôi phục máy ảnh (cần quyền Root)");
        put("SETTINGS", "НАСТРОЙКИ", "CÀI ĐẶT");
        put("Auto Brightness Fix", "Фикс автояркости", "Sửa lỗi độ sáng tự động");
        put("Adapts Xiaomi 15T Pro light sensors to the ColorOS ambience engine.", "Адаптирует датчики освещённости Xiaomi 15T Pro для движка ColorOS.", "Điều chỉnh cảm biến ánh sáng Xiaomi 15T Pro tương thích với ColorOS.");
        put("Dual-ALS Sensor Fusion", "Синхронизация двух датчиков ALS", "Hợp nhất cảm biến ALS kép");
        put("Combines front RGBC and rear ambient light sensors.", "Объединяет передний RGBC и задний датчики освещённости.", "Kết hợp cảm biến RGBC trước và cảm biến ánh sáng sau.");
        put("OLED Screen Glow Subtraction", "Компенсация свечения OLED-экрана", "Khử ánh sáng màn hình OLED");
        put("Removes display light leakage in dark rooms.", "Устраняет засвет от дисплея в тёмных помещениях.", "Loại bỏ rò rỉ ánh sáng màn hình trong phòng tối.");
        put("Dark Room Brightness Floor", "Нижний порог яркости в темноте", "Ngưỡng độ sáng phòng tối");
        put("Keeps minimum auto-brightness comfortable in the dark.", "Поддерживает комфортную минимальную автояркость в темноте.", "Giữ độ sáng tự động tối thiểu dễ chịu trong bóng tối.");
        put("Enable power button as action button", "Кнопка питания как кнопка действия", "Dùng nút nguồn làm nút tác vụ");
        put("You can easily turn off the Action Button by selecting its behavior to nothing in the settings, but I still have added the toggle, whatever.", "Кнопку действия можно отключить в системных настройках, выбрав «Нет действия», но переключатель всё равно добавлен.", "Bạn có thể tắt Nút tác vụ trong cài đặt hệ thống bằng cách chọn không có hành động, nhưng nút gạt này vẫn được thêm vào.");
        put("Breeno AI", "Breeno AI", "Breeno AI");
        put("Enable Breeno AI with Action Button, activates on holding power button for one second.", "Запуск Breeno AI кнопкой действия при удержании кнопки питания в течение 1 секунды.", "Bật Breeno AI bằng Nút tác vụ, kích hoạt khi giữ nút nguồn trong 1 giây.");
        put("Ringing Mode Vibration Sync", "Синхронизация вибрации режима звонка", "Đồng bộ rung chế độ chuông");
        put("Fixes the problem where notifications randomly start vibrating with vibrate mode off.", "Исправляет проблему, когда уведомления начинают вибрировать при выключенной вибрации.", "Khắc phục lỗi thông báo tự động rung dù đã tắt chế độ rung.");
        put("How it works:\n• You hold a power button for 5 seconds — Power Menu opens.\n• Double press and hold — Action starts.", "Как это работает:\n• Удерживайте кнопку питания 5 секунд — откроется меню питания.\n• Двойное нажатие и удержание — запуск действия.", "Cách hoạt động:\n• Giữ nút nguồn 5 giây — mở Menu nguồn.\n• Nhấn đúp và giữ — thực hiện tác vụ.");
        put("Unlock Action Button Settings", "Разблокировать настройки кнопки действия", "Mở khóa cài đặt Nút tác vụ");
        put("Enables Action Button menu in ColorOS Settings.", "Включает меню кнопки действия в настройках ColorOS.", "Bật menu Nút tác vụ trong Cài đặt ColorOS.");
        put("Power Hold Remapping", "Переназначение удержания питания", "Gán lại thao tác giữ nút nguồn");
        put("Triggers your chosen Action Button shortcut on hold.", "Запускает выбранное действие при удержании кнопки.", "Kích hoạt phím tắt Nút tác vụ đã chọn khi giữ.");
        put("Restart Required Scopes (Reboot)", "Перезагрузить нужные процессы (Ребут)", "Khởi động lại tiến trình (Khởi động lại)");
        put("Restart Required Scopes", "Перезагрузка нужных процессов", "Khởi động lại tiến trình");
        put("Reboot Device?", "Перезагрузить устройство?", "Khởi động lại thiết bị?");
        put("A reboot is required to apply the installed module changes. Do you want to reboot now?", "Для применения изменений установленного модуля требуется перезагрузка. Перезагрузить сейчас?", "Cần khởi động lại để áp dụng thay đổi của mô-đun đã cài đặt. Khởi động lại ngay?");
        put("Restarting the system scope required for %s will reboot your device. Reboot now?", "Перезапуск системного процесса для «%s» приведёт к перезагрузке устройства. Перезагрузить сейчас?", "Khởi động lại tiến trình hệ thống cho \"%s\" sẽ khởi động lại thiết bị. Khởi động lại ngay?");
        put("Delete Flashlight Module?", "Удалить модуль фонарика?", "Xóa mô-đun Đèn pin?");
        put("Vibration Patch (Klimt Vibration patch)", "Патч вибрации (Klimt Vibration patch)", "Bản vá Rung (Klimt Vibration patch)");
        put("Triggers SiH688x continuous buzz on incoming notification, ringtone, and alarm vibrations when ColorOS RTP waveforms are dropped.", "Включает непрерывную вибрацию SiH688x для уведомлений, звонков и будильников, когда ColorOS сбрасывает RTP-эффекты.", "Kích hoạt rung liên tục SiH688x cho thông báo, nhạc chuông và báo thức khi dạng sóng RTP của ColorOS bị bỏ qua.");
        put("Delete Vibration Patch?", "Удалить патч вибрации?", "Xóa bản vá rung?");
        put("Are you sure you want to delete the Klimt Vibration patch module? A reboot will be required to revert changes.", "Вы уверены, что хотите удалить модуль Klimt Vibration patch? Для отката изменений потребуется перезагрузка.", "Bạn có chắc muốn xóa mô-đun Klimt Vibration patch? Cần khởi động lại để hoàn tác các thay đổi.");
        put("Camera version is inappropriate, install the working version from github release 5.0.2", "Неподходящая версия камеры, установите рабочую версию из релиза 5.0.2 на GitHub", "Phiên bản máy ảnh không phù hợp, hãy cài đặt phiên bản hoạt động từ bản phát hành 5.0.2 trên GitHub");
        put("Fun", "Развлечения", "Thú vị");
        put("iOS-like clock position", "Позиция часов как в iOS", "Vị trí đồng hồ giống iOS");
        put("Shifts the clock a little upward, changes may be not noticeable at first glance. (The clock is literally moved up by few pixels, applied to all clocks)", "Немного сдвигает часы вверх, изменения могут быть не сразу заметны. (Часы буквально сдвигаются вверх на несколько пикселей, применяется ко всем часам)", "Dịch đồng hồ lên trên một chút, thay đổi có thể không rõ ngay từ cái nhìn đầu tiên. (Đồng hồ thực sự được dịch lên vài pixel, áp dụng cho mọi kiểu đồng hồ)");
        put("Restart required scopes", "Перезапустить нужные области", "Khởi động lại các phạm vi cần thiết");
        put("Restarting required scopes...", "Перезапуск нужных областей...", "Đang khởi động lại các phạm vi cần thiết...");
        put("FPS Max unlock", "Разблокировка FPS Max", "Mở khóa FPS Max");
        put("Unlocks 144 Hz choice when high refresh rate is set. Requires a reboot if you haven't rebooted at least once since installing the app.", "Разблокирует выбор 144 Гц при высокой частоте обновления. Требуется перезагрузка, если вы ещё не перезагружали устройство после установки приложения.", "Mở khóa tùy chọn 144 Hz khi bật tần số quét cao. Cần khởi động lại nếu bạn chưa khởi động lại ít nhất một lần kể từ khi cài đặt ứng dụng.");
        put("FPS Max unlock enabled", "Разблокировка FPS Max включена", "Đã bật mở khóa FPS Max");
        put("FPS Max unlock disabled", "Разблокировка FPS Max отключена", "Đã tắt mở khóa FPS Max");
        put("Apply", "Применить", "Áp dụng");
        put("Save", "Сохранить", "Lưu");
        put("Write only the series/model name without \"Xiaomi\":\n(e.g. 15T Pro, 15 Ultra, Pad 6)", "Введите только серию/модель без «Xiaomi»:\n(напр. 15T Pro, 15 Ultra, Pad 6)", "Chỉ nhập tên dòng/mẫu máy không cần \"Xiaomi\":\n(ví dụ: 15T Pro, 15 Ultra, Pad 6)");
        put("e.g. 15T Pro", "напр. 15T Pro", "ví dụ: 15T Pro");
        put("Enter custom maximum zoom between %d and %d:", "Введите максимальный зум от %d до %d:", "Nhập mức thu phóng tối đa từ %d đến %d:");
        put("ZOOMING", "ЗУМ", "ЗУМ", "THU PHÓNG");
        put("Smooth Zooming", "Плавный зум", "Плавний зум", "Thu phóng mượt mà");
        put("Smoothly animate preview zoom across all Photo and Video modes.", "Плавная анимация зума превью во всех режимах Фото и Видео.", "Плавна анімація зуму перегляду в усіх режимах Фото та Відео.", "Tạo hiệu ứng thu phóng mượt mà trên tất cả chế độ Ảnh và Video.");
        put("Smooth Zoom Speed", "Скорость плавного зума", "Швидкість плавного зуму", "Tốc độ thu phóng mượt");
        put("150ms (Fast)", "150мс (Быстро)", "150мс (Швидко)", "150ms (Nhanh)");
        put("400ms (Default)", "400мс (По умолч.)", "400мс (Стандарт)", "400ms (Mặc định)");
        put("700ms (Slow)", "700мс (Медленно)", "700мс (Повільно)", "700ms (Chậm)");
        put("Enter custom smooth zoom speed in ms between %d and %d:", "Введите скорость плавного зума (мс) от %d до %d:", "Введіть швидкість плавного зуму (мс) від %d до %d:", "Nhập tốc độ thu phóng mượt (ms) từ %d đến %d:");
        put("Enhanced zoom buttons", "Улучшенные кнопки зума", "Покращені кнопки зуму", "Nút thu phóng nâng cao");
        put("Replaces the 2x zoom button with 2.5x and adds a dedicated 10x zoom button in Photo and Video modes.", "Заменяет кнопку 2x на 2.5x и добавляет отдельную кнопку 10x в режимах Фото и Видео.", "Замінює кнопку 2x на 2.5x і додає окрему кнопку 10x у режимах Фото та Відео.", "Thay thế nút 2x bằng 2.5x và thêm nút thu phóng 10x riêng trong chế độ Ảnh và Video.");
        put("100x (Original)", "100x (Оригинал)", "100x (Оригінал)", "100x (Mặc định)");
        put("15x (Original)", "15x (Оригинал)", "15x (Оригінал)", "15x (Mặc định)");
        put("4K60 Instant Lens Switching", "Мгновенное переключение камер в 4K60", "Миттєве перемикання камер у 4K60", "Chuyển ống kính tức thì ở 4K60");
        put("Enables Video SAT in 4K 60fps for instant lens switching without delay, including 0.6x ultrawide and switching during recording.", "Включает Video SAT в 4K 60fps для переключения камер без задержки, включая 0.6x и переключение во время записи.", "Вмикає Video SAT у 4K 60fps для перемикання камер без затримки, включно з 0.6x та перемиканням під час запису.", "Bật Video SAT ở 4K 60fps để chuyển ống kính không độ trễ, hỗ trợ góc siêu rộng 0.6x và chuyển khi đang quay.");
        put("PHOTO QUALITY", "КАЧЕСТВО ФОТО", "ЯКІСТЬ ФОТО", "CHẤT LƯỢNG ẢNH");
        put("10x+ Sharpness Boost", "Повышение резкости 10x+", "Підвищення різкості 10x+", "Tăng độ nét 10x+");
        put("Forces high-quality edge sharpening and 100% JPEG quality on Photo captures at 10x zoom and above.", "Принудительно включает качественную резкость краёв и 100% качество JPEG при съёмке фото от 10x и выше.", "Примусово вмикає якісну різкість країв і 100% якість JPEG під час зйомки фото від 10x і вище.", "Ép làm nét cạnh chất lượng cao và chất lượng JPEG 100% khi chụp ảnh từ mức thu phóng 10x trở lên.");
        put("Theme", "Тема", "Giao diện");
        put("Light", "Светлая", "Sáng");
        put("Dark", "Тёмная", "Tối");
        put("Appearance & Motion", "Внешний вид и анимации", "Giao diện & Chuyển động");
        put("Aurora Background", "Фон Aurora", "Nền Aurora");
        put("Animated shader background in dark mode", "Анимированный шейдерный фон в тёмной теме", "Nền shader động ở chế độ tối");
        put("Reduce Motion", "Уменьшить анимации", "Giảm chuyển động");
        put("Disable entrance and press scale animations", "Отключить анимации появления и нажатия", "Tắt hoạt ảnh xuất hiện và nhấn");
        put("Behavior & Feedback", "Поведение и отклик", "Hành vi & Phản hồi");
        put("Haptic Feedback", "Виброотклик", "Phản hồi rung");
        put("Vibrate on button and switch interactions", "Вибрация при нажатии кнопок и переключателей", "Rung khi chạm nút và công tắc");
        put("Confirm Reset", "Подтверждать сброс", "Xác nhận đặt lại");
        put("Ask before resetting all module settings", "Спрашивать перед сбросом всех настроек", "Hỏi trước khi đặt lại tất cả cài đặt");
        put("Default Tab on Launch", "Вкладка при запуске", "Tab mặc định khi mở");
        put("Diagnostics & Backup", "Диагностика и резервное копирование", "Chẩn đoán & Sao lưu");
        put("Save Hook Logs", "Сохранить логи хуков", "Lưu nhật ký hook");
        put("Saved logs to Download/openklimt_logs.txt", "Логи сохранены в Download/openklimt_logs.txt", "Đã lưu nhật ký vào Download/openklimt_logs.txt");
        put("Failed to save logs", "Не удалось сохранить логи", "Không thể lưu nhật ký");
        put("Are you sure you want to reset all module settings to defaults?", "Вы уверены, что хотите сбросить все настройки модуля по умолчанию?", "Bạn có chắc chắn muốn đặt lại tất cả cài đặt về mặc định không?");
        put("Reset", "Сбросить", "Đặt lại");
        put("Misc", "Разное", "Khác");
        put("Gallery AI Retouch fix", "Фикс AI-ретуши в Галерее", "Sửa lỗi AI Retouch Thư viện");
        put("Fixes third gallery page \"Create\"", "Исправляет третью страницу Галереи «Создать»", "Sửa trang thứ ba \"Tạo\" trong Thư viện");
        put("Gallery AI Retouch fix enabled", "Фикс AI-ретуши в Галерее включён", "Đã bật sửa lỗi AI Retouch Thư viện");
        put("Gallery AI Retouch fix disabled", "Фикс AI-ретуши в Галерее отключён", "Đã tắt sửa lỗi AI Retouch Thư viện");
        put("Keep gallery filter", "Сохранять фильтр галереи", "Giữ bộ lọc Thư viện");
        put("Keeps selected Photos tab filter (e.g. hide user albums) after reopening Gallery", "Сохраняет выбранный фильтр во вкладке «Фото» (например, скрытие пользовательских альбомов) после перезапуска Галереи", "Giữ bộ lọc đã chọn trong tab Ảnh sau khi mở lại Thư viện");
        put("Keep gallery filter enabled", "Сохранение фильтра галереи включено", "Đã bật giữ bộ lọc Thư viện");
        put("Keep gallery filter disabled", "Сохранение фильтра галереи выключено", "Đã tắt giữ bộ lọc Thư viện");
        put("Camera port fixes", "Фиксы порта камеры", "Sửa lỗi port máy ảnh");
        put("Patches camera/HAL SELinux denials and enables in-sensor zoom (2x-4.9x) for testing.", "Исправляет отказы SELinux камеры/HAL и включает внутрисенсорный зум (2x–4.9x) для тестирования.", "Vá lỗi từ chối SELinux máy ảnh/HAL và bật thu phóng trong cảm biến (2x-4.9x) để thử nghiệm.");
        put("Camera port fixes enabled", "Фиксы порта камеры включены", "Đã bật sửa lỗi port máy ảnh");
        put("Camera port fixes disabled", "Фиксы порта камеры отключены", "Đã tắt sửa lỗi port máy ảnh");
        put("Port cleanup", "Очистка порта", "Dọn dẹp port");
        put("Patches battery/audio/logd SELinux denials and silences vendor_touch_helper & IUrcc audit spam.", "Исправляет отказы SELinux батареи/аудио/logd и убирает спам аудита vendor_touch_helper и IUrcc.", "Vá lỗi từ chối SELinux pin/âm thanh/logd và tắt spam nhật ký kiểm tra vendor_touch_helper & IUrcc.");
        put("Port cleanup enabled", "Очистка порта включена", "Đã bật dọn dẹp port");
        put("Port cleanup disabled (reboot to revert SELinux)", "Очистка порта отключена (перезагрузите для сброса SELinux)", "Đã tắt dọn dẹp port (khởi động lại để khôi phục SELinux)");
        put("Unsupported device (Xiaomi 15T Pro / klimt required)", "Неподдерживаемое устройство (требуется Xiaomi 15T Pro / klimt)", "Thiết bị không được hỗ trợ (yêu cầu Xiaomi 15T Pro / klimt)");
        put("Launcher", "Лаунчер", "Trình khởi chạy");
        put("SETTINGS", "НАСТРОЙКИ", "CÀI ĐẶT");
        put("Dark folder open background", "Тёмный фон при открытии папок", "Nền tối khi mở thư mục");
        put("Replaces the bluish wallpaper blur tint when opening folders with a neutral dark tint.", "Заменяет синеватый оттенок размытия при открытии папки на нейтральный тёмный.", "Thay thế sắc xanh khi làm mờ hình nền lúc mở thư mục bằng tông tối trung tính.");
        put("Better Global Search", "Улучшенный глобальный поиск", "Tìm kiếm toàn cầu nâng cao");
        put("Replaces the launcher search pill with a liquid-glass morphing searchbox when pulled up or tapped.", "Заменяет строку поиска лаунчера на плавно раскрывающийся поиск с эффектом жидкого стекла при свайпе вверх или нажатии.", "Thay thế thanh tìm kiếm của trình khởi chạy bằng hộp tìm kiếm kính lỏng biến hình khi kéo lên hoặc chạm.");
        put("Auto-disable Better Global Search on reboot", "Автоотключение поиска при перезагрузке", "Tự tắt tìm kiếm khi khởi động lại");
        put("Safety guard: turns off Better Global Search on the next reboot to prevent launcher crash loops.", "Защита от сбоев: отключает улучшенный поиск после перезагрузки, чтобы избежать циклического вылета лаунчера.", "Bảo vệ an toàn: tự tắt Tìm kiếm toàn cầu nâng cao ở lần khởi động lại tiếp theo để tránh lỗi vòng lặp trình khởi chạy.");
        put("Restart Launcher", "Перезапустить лаунчер", "Khởi động lại Trình khởi chạy");
        put("Wallpaper", "Обои", "Hình nền");
        put("Lock dynamic wallpaper time and weather.", "Фиксирует время и погоду динамических обоев.", "Khóa thời gian và thời tiết của hình nền động.");
        put("Lock time & weather", "Зафиксировать время и погоду", "Khóa thời gian & thời tiết");
        put("Keeps dynamic wallpapers locked to your current time and weather without changing.", "Всегда удерживает динамические обои на текущем времени и погоде без изменений.", "Luôn giữ hình nền động ở thời gian và thời tiết hiện tại mà không thay đổi.");
        put("Restart Wallpaper Engine", "Перезапустить движок обоев", "Khởi động lại bộ máy hình nền");
        put("Wallpaper engine restarted", "Движок обоев перезапущен", "Đã khởi động lại bộ máy hình nền");
        put("Language, appearance, scopes, and backup.", "Язык, внешний вид, области и резервная копия.", "Ngôn ngữ, giao diện, phạm vi và sao lưu.");
        put("Good night.", "Спокойной ночи.", "Chúc ngủ ngon.");
        put("Good morning.", "Доброе утро.", "Chào buổi sáng.");
        put("Good day.", "Добрый день.", "Chúc một ngày tốt lành.");
        put("Good afternoon.", "Добрый день.", "Chào buổi chiều.");
        put("Good evening.", "Добрый вечер.", "Chúc buổi tối.");
        put("Appearance & Behavior", "Внешний вид и поведение", "Giao diện & Hành vi");
        put("Aurora background", "Фон «Аврора»", "Nền Aurora");
        put("Animated purple shader behind the main pages.", "Анимированный фиолетовый шейдер на главных страницах.", "Hiệu ứng shader tím động phía sau các trang chính.");
        put("Auto-fix Xposed permissions", "Авто-исправление прав Xposed", "Tự động sửa quyền Xposed");
        put("Ensure module preferences stay world-readable.", "Поддерживает доступность настроек модуля для чтения.", "Đảm bảo tùy chọn mô-đun luôn đọc được.");
        put("Haptic feedback", "Тактильный отклик", "Phản hồi rung");
        put("Vibrate subtly when toggling switches.", "Лёгкая вибрация при переключении тумблеров.", "Rung nhẹ khi bật/tắt công tắc.");
        put("Reduce animations", "Уменьшить анимации", "Giảm hiệu ứng");
        put("Skip cascaded entrance animations on pages.", "Отключает каскадные анимации появления на страницах.", "Bỏ qua hiệu ứng xuất hiện nối tiếp trên các trang.");
        put("Quick Actions & Scopes", "Быстрые действия и области", "Thao tác nhanh & Phạm vi");
        put("Fix Xposed Permissions", "Исправить права Xposed", "Sửa quyền Xposed");
        put("Permissions fixed", "Права исправлены", "Đã sửa quyền");
        put("Restart Hooked Scopes", "Перезапустить области модулей", "Khởi động lại các phạm vi");
        put("Hooked scopes restarted", "Области модулей перезапущены", "Đã khởi động lại các phạm vi");
        put("Open LSPosed Manager", "Открыть LSPosed Manager", "Mở LSPosed Manager");
        put("Reboot Device", "Перезагрузить устройство", "Khởi động lại thiết bị");
        put("Backup & Reset", "Резервная копия и сброс", "Sao lưu & Đặt lại");
        put("Export Settings", "Экспорт настроек", "Xuất cài đặt");
        put("Exported to Download/openklimt_backup.json", "Экспортировано в Download/openklimt_backup.json", "Đã xuất ra Download/openklimt_backup.json");
        put("Export failed", "Ошибка экспорта", "Xuất thất bại");
        put("Import Settings", "Импорт настроек", "Nhập cài đặt");
        put("Settings imported", "Настройки импортированы", "Đã nhập cài đặt");
        put("Backup file not found", "Файл резервной копии не найден", "Không tìm thấy tệp sao lưu");
        put("Reset All Settings", "Сбросить все настройки", "Đặt lại tất cả cài đặt");
        put("Settings reset", "Настройки сброшены", "Đã đặt lại cài đặt");
        HashMap map = new HashMap();
        map.put("Main", "Головна");
        map.put("Home", "Головна");
        map.put("About", "Про додаток");
        map.put("Settings", "Налаштування");
        map.put("Logs", "Журнал");
        map.put("Search settings & modules...", "Пошук налаштувань та модулів...");
        map.put("No matching settings", "Нічого не знайдено");
        map.put("Quick Jump", "Швидкий перехід");
        map.put("Search History", "Історія пошуку");
        map.put("No search history yet", "Історія пошуку порожня");
        map.put("Search toggles, sliders & settings", "Пошук перемикачів, повзунків і налаштувань");
        map.put("Nothing searched yet", "Поки нічого не шукали");
        map.put("Active Toggles", "Активні перемикачі");
        map.put("No active toggles", "Немає активних перемикачів");
        map.put("Slider settings", "Налаштування повзунка");
        map.put("Pull down to close the search", "Потягніть униз, щоб закрити пошук");
        map.put("Tip: Swipe up on the dockbar to open search", "Порада: потягніть докбар угору, щоб відкрити пошук");
        map.put("Camera", "Камера");
        map.put("Full shotsteady, auto fps drop, zoom adjustment and some always active features.", "Повна стабілізація, авто-скидання FPS, налаштування зуму та завжди активні функції.");
        map.put("Brightness (Sensor Adapter)", "Яскравість (адаптер датчика)");
        map.put("Auto Brightness.", "Автояскравість.");
        map.put("Action button", "Кнопка дії");
        map.put("Switches Action Button functionality to Power Button (Hold).", "Перемикає кнопку дії на функцію кнопки живлення (утримання).");
        map.put("Root access required", "Потрібен Root-доступ");
        map.put("LSPosed access required", "Потрібен доступ LSPosed");
        map.put("Unsupported device: Xiaomi 15T Pro (klimt) required", "Непідтримуваний пристрій: потрібен Xiaomi 15T Pro (klimt)");
        map.put("Root access required to unlock Camera scope", "Для розділу Камери потрібен Root-доступ");
        map.put("LSPosed access required to unlock Brightness scope", "Для розділу Яскравості потрібен LSPosed");
        map.put("LSPosed access required to unlock Action button scope", "Для розділу Кнопки дії потрібен LSPosed");
        map.put("Audio", "Аудіо");
        map.put("OReality sound effects and audio UI fixes.", "Виправлення звукових ефектів OReality та інтерфейсу аудіо.");
        map.put("LSPosed access required to unlock Audio scope", "Для розділу Аудіо потрібен LSPosed");
        map.put("Fix OReality Sound Effects", "Виправити звукові ефекти OReality");
        map.put("Unlocks Sound Effects selector and restores OReality mode cards by separating Spatial Audio from combined effect mode.", "Розблоковує вибір звукових ефектів і повертає картки режимів OReality, відокремлюючи Просторове аудіо від комбінованого режиму.");
        map.put("After enabling, open Sound Effects and select OReality to edit Smart, Realistic, Fidelity, and Custom EQ modes.", "Після ввімкнення відкрийте «Звукові ефекти» та виберіть OReality, щоб налаштувати режими «Розумний», «Реалістичний», «Точний» та «Еквалайзер».");
        map.put("Open Sound Effects Settings", "Відкрити налаштування звукових ефектів");
        map.put("Fix The Low Volume", "Фікс тихої гучності");
        map.put("Fix low volume being too loud", "Виправляє надто гучний мінімальний рівень звуку");
        map.put("Improve start vibration", "Покращена вібрація запуску");
        map.put("Plays three crisp, strong linear-motor thuds when an Action Button shortcut starts.", "Відтворює три чіткі потужні імпульси лінійного вібромотора під час запуску дії.");
        map.put("Vibration", "Вібрація");
        map.put("Linear-motor haptics for Action Button, sliders, charging, and fingerprint.", "Налаштування тактильного відгуку для кнопки дії, повзунків, заряджання та відбитка.");
        map.put("LSPosed access required to unlock Vibration scope", "Для розділу Вібрації потрібен LSPosed");
        map.put("QS brightness & torch sliders", "Повзунки яскравості та ліхтарика");
        map.put("Adds subtle linear-motor detents while dragging Quick Settings brightness and torch sliders.", "Додає легкі тактильні клацання під час регулювання яскравості та ліхтарика в шторці.");
        map.put("Charger plug-in pulse", "Імпульс під час підключення зарядки");
        map.put("Plays a two-stage linear-motor pulse when connecting a charger.", "Відтворює двофазний тактильний імпульс під час підключення зарядного пристрою.");
        map.put("Fingerprint unlock & error", "Розблокування та помилка відбитка");
        map.put("Uses a crisp tick on unlock and two strong thuds on fingerprint error.", "Чіткий відгук при розблокуванні та два потужні імпульси при помилці відбитка.");
        map.put("Camera haptics", "Вібрація в Камері");
        map.put("Restores shutter, zoom dial, mode switch, and slider haptics in Xiaomi Camera.", "Відновлює тактильний відгук кнопки затвора, кільця зуму, перемикання режимів і повзунків у Камері Xiaomi.");
        map.put("Restart Vibration Scopes", "Перезапустити додатки Вібрації");
        map.put("Vibration scopes restarted (System UI, Oplus Gesture, Camera)", "Додатки перезапущено (System UI, Oplus Gesture, Камера)");
        map.put("Cant check installed modules without root access", "Неможливо перевірити модулі без Root-доступу");
        map.put("Root access required to manage modules", "Для керування модулями потрібен Root-доступ");
        map.put("Unable to open link", "Не вдалося відкрити посилання");
        map.put("WebUI index.html not found", "Файл WebUI index.html не знайдено");
        map.put("If any of access didn't appear even after turning them on, try re-entering the app", "Якщо якийсь із доступів не з'явився навіть після ввімкнення, спробуйте перезайти в додаток");
        map.put("Complete", "Завершити");
        map.put("System Default", "Системна");
        map.put("Check Status", "Перевірити статус");
        map.put("Task Manager", "Диспетчер завдань");
        map.put("You sure want to kill the app?", "Ви впевнені, що хочете завершити додаток?");
        map.put("No", "Ні");
        map.put("Yes", "Так");
        map.put("Battery & Load", "Батарея і навантаження");
        map.put("Level", "Рівень");
        map.put("CPU temperature", "Температура CPU");
        map.put("Battery temperature", "Температура батареї");
        map.put("CPU usage", "Завантаження CPU");
        map.put("RAM usage", "Використання RAM");
        map.put("Current (kernel)", "Струм (ядро)");
        map.put("Load average", "Load average");
        map.put("Uptime", "Uptime");
        map.put("Last Applied", "Останнє застосування");
        map.put("Refresh", "Оновити");
        map.put("Apply Now", "Застосувати зараз");
        map.put("OPLUS Audio Effects", "Аудіо-ефекти OPLUS");
        map.put("Kills the retry loop of the AudioX service", "Гасить ретрай-цикл зламаного AudioX");
        map.put("Disable LE Audio", "LE Audio вимк.");
        map.put("Stops the BT stack from retrying missing hardware", "BT-стек не стукає в неіснуючий модуль");
        map.put("Battery / Background", "Батарея / фон");
        map.put("Disable BG Scanning", "Фонове сканування вимк.");
        map.put("Wi-Fi & Bluetooth always-available scanning", "Wi-Fi/Bluetooth «scanning always available»");
        map.put("Force Doze", "Форсувати Doze");
        map.put("Enforce light and deep doze every boot", "Кожного запуску вмикати light/deep Doze");
        map.put("Trim Doze Whitelist", "Чистити Doze-whitelist");
        map.put("Removes OPLUS bloat & updaters from power exceptions", "Прибирає OPLUS-апдейтеры з винятків");
        map.put("Throttle Chatty Logs", "Тротлінг лог-тегів");
        map.put("Reduces spammy log tags (saves logd CPU)", "Приглушує балакучі теги (CPU logd)");
        map.put("Extra Tweaks", "Додатково");
        map.put("Restricted Standby Bucket (space-separated package names)", "Restricted standby-bucket (пакети через пробіл)");
        map.put("Save", "Зберегти");
        map.put("Save & Apply", "Зберегти і застосувати");
        map.put("Sort by CPU", "За CPU");
        map.put("Sort by RAM", "За RAM");
        map.put("Module Logs", "Журнал модуля");
        map.put("Clear", "Очистити");
        map.put("Saved! Will apply after reboot", "Збережено! Застосується після перезавантаження");
        map.put("Applying tweaks…", "Застосування твіків…");
        map.put("LSPosed", "LSPosed");
        map.put("Root", "Root");
        map.put("Modules", "Модулі");
        map.put("Modules & Fixes", "Модулі та фікси");
        map.put("COS Tweaks", "COS Tweaks");
        map.put("Original by: @x32db", "Оригінал: @x32db");
        map.put("Additional tweaks for ColorOS 17+.", "Додаткові твіки для ColorOS 17+.");
        map.put("Flashlight Module (KlimtTFix)", "Модуль ліхтарика (KlimtTFix)");
        map.put("Flash a module to make Torch brightness work correctly!", "Встановіть модуль для коректної роботи яскравості ліхтарика!");
        map.put("Flash", "Встановити");
        map.put("Install", "Встановити");
        map.put("Update", "Оновити");
        map.put("Delete", "Видалити");
        map.put("Uninstall", "Видалити");
        map.put("Open", "Відкрити");
        map.put("Active", "Активний");
        map.put("ACTIVE", "АКТИВНИЙ");
        map.put("Inactive", "Неактивний");
        map.put("Installed", "Встановлено");
        map.put("Not installed", "Не встановлено");
        map.put("Delete COS Tweaks?", "Видалити COS Tweaks?");
        map.put("Are you sure you want to delete the COS Tweaks module? This will remove it from system modules.", "Ви впевнені, що хочете видалити модуль COS Tweaks? Його буде видалено із системних модулів.");
        map.put("Are you sure you want to delete the KlimtTFix module? This will remove it from system modules.", "Ви впевнені, що хочете видалити модуль KlimtTFix? Його буде видалено із системних модулів.");
        map.put("Are you sure you want to delete the Ring Mode Vibration Sync module? This will remove it from system modules.", "Ви впевнені, що хочете видалити модуль Ring Mode Vibration Sync? Його буде видалено із системних модулів.");
        map.put("COS Tweaks was installed. Reboot your device to activate the module and open Tweaks settings.", "COS Tweaks встановлено. Перезавантажте пристрій для активації модуля та відкриття налаштувань.");
        map.put("Lsposed: ", "LSPosed: ");
        map.put("Root: ", "Root: ");
        map.put("active", "активний");
        map.put("inactive", "неактивний");
        map.put("Reboot Required", "Потрібне перезавантаження");
        map.put("Reboot device now to apply changes?", "Перезавантажити пристрій зараз для застосування змін?");
        map.put("Reboot", "Перезавантажити");
        map.put("Cancel", "Скасувати");
        map.put("Creators & Contributors", "Творці та учасники");
        map.put("Creators: @kernelklimt", "Творці: @kernelklimt");
        map.put("Special thanks to", "Особлива подяка");
        map.put("@x32db — WebUI & Tweaks Module Developer", "@x32db — розробник WebUI та модуля твіків");
        map.put("Additional manager app for Xiaomi 15T Pro on ColorOS 17 Port. Basically it's mostly just fixes and more features.", "Додатковий менеджер для Xiaomi 15T Pro на порті ColorOS 17. Переважно це виправлення помилок та нові функції.");
        map.put("Unsupported device (modules & fixes blocked)", "Непідтримуваний пристрій (модулі та фікси заблоковано)");
        map.put("Language and WebUI cache.", "Мова та кеш WebUI.");
        map.put("Language", "Мова");
        map.put("Choose app and WebUI language", "Виберіть мову додатка та WebUI");
        map.put("Clear WebUI Cache", "Очистити кеш WebUI");
        map.put("Clear cached files and reload WebUI", "Видалити кешовані файли та перезавантажити WebUI");
        map.put("WebUI cache cleared", "Кеш WebUI очищено");
        map.put("VIDEO STABILIZATION", "СТАБІЛІЗАЦІЯ ВІДЕО");
        map.put("Unlock Full ShootSteady", "Розблокувати повний ShootSteady");
        map.put("Enable ShootSteady (SuperEIS) & EIS in 1080p 60fps, 4K 30fps, and 4K 60fps (Video & Pro Video).", "Увімкнути ShootSteady (SuperEIS) і EIS у 1080p 60fps, 4K 30fps та 4K 60fps (Відео і Про-відео).");
        map.put("VIDEO CAPTURE", "ЗАПИС ВІДЕО");
        map.put("Turn Off Auto Framerate", "Вимкнути авто-FPS");
        map.put("Disables automatic framerate drop in low light or heat, locking constant frame rate (e.g. steady 60 FPS).", "Вимикає автоматичне зниження FPS при слабкому освітленні або нагріві, фіксуючи постійну частоту кадрів.");
        map.put("PHOTO TELEPHOTO ZOOM", "ТЕЛЕФОТО ЗУМ (ФОТО)");
        map.put("Maximum Photo Zoom", "Макс. зум фото");
        map.put("Override default 100x maximum zoom in Photo mode (10x – 200x).", "Змінити стандартний ліміт 100x зуму в режимі Фото (10x – 200x).");
        map.put("Adjust Maximum Photo Zoom", "Налаштувати макс. зум фото");
        map.put("VIDEO TELEPHOTO ZOOM", "ТЕЛЕФОТО ЗУМ (ВІДЕО)");
        map.put("Maximum Video Zoom", "Макс. зум відео");
        map.put("Override default 15x maximum zoom in Video mode (15x – 125x).", "Змінити стандартний ліміт 15x зуму в режимі Відео (15x – 125x).");
        map.put("Adjust Maximum Video Zoom", "Налаштувати макс. зум відео");
        map.put("IMAGE AND WATERMARKS", "ФОТО ТА ВОДЯНІ ЗНАКИ");
        map.put("Turn on Watermark", "Завжди вмикати водяний знак");
        map.put("Keep photo watermark always enabled and prevent it from turning off when closing the camera.", "Тримати водяний знак завжди ввімкненим і не скидати при закритті камери.");
        map.put("WATERMARK DEVICE MODEL", "МОДЕЛЬ НА ВОДЯНОМУ ЗНАЦІ");
        map.put("Custom Watermark Device Model", "Своя назва моделі");
        map.put("Replaces 'PHONE' in the photo watermark with your chosen model name.", "Замінює 'PHONE' на водяному знаці вибраною назвою моделі.");
        map.put("Custom Model Text", "Текст моделі");
        map.put("CAMERA RECOVERY & WATCHDOG", "ВІДНОВЛЕННЯ КАМЕРИ");
        map.put("Auto Stuck Detect", "Автовизначення зависання");
        map.put("Continuous real-time background watchdog detects camera crashes, preview freezes, and launch errors, automatically running the unstuck routine.", "Фоновий моніторинг у реальному часі відстежує збої та зависання камери й автоматично відновлює її роботу.");
        map.put("ALWAYS ACTIVE FEATURES", "ЗАВЖДИ АКТИВНІ ФУНКЦІЇ");
        map.put("Using ShootSteady with ultrawide on 1080/60 makes video look like drunk lol", "Використання ShootSteady на ультраширику в 1080/60 робить відео п'яним лол");
        map.put("Stabilization may not work correctly in pro mode", "Стабілізація може працювати некоректно в Pro-режимі");
        map.put("Restart Camera Scope", "Перезапустити камеру");
        map.put("Unstuck (if the camera got bugged)", "Скинути (якщо камера зависла)");
        map.put("Camera scope restarted", "Процес камери перезапущено");
        map.put("Camera unstuck (reset to 1080p 60fps)", "Камеру скинуто (1080p 60fps)");
        map.put("Failed to unstuck camera (root required)", "Не вдалося скинути камеру (потрібен Root)");
        map.put("SETTINGS", "НАЛАШТУВАННЯ");
        map.put("Auto Brightness Fix", "Фікс автояскравості");
        map.put("Adapts Xiaomi 15T Pro light sensors to the ColorOS ambience engine.", "Адаптує датчики освітленості Xiaomi 15T Pro для рушія ColorOS.");
        map.put("Dual-ALS Sensor Fusion", "Синхронізація двох датчиків ALS");
        map.put("Combines front RGBC and rear ambient light sensors.", "Об'єднує передній RGBC і задній датчики освітленості.");
        map.put("OLED Screen Glow Subtraction", "Компенсація світіння OLED-екрана");
        map.put("Removes display light leakage in dark rooms.", "Усуває засвіт від дисплея в темних приміщеннях.");
        map.put("Dark Room Brightness Floor", "Нижній поріг яскравості в темряві");
        map.put("Keeps minimum auto-brightness comfortable in the dark.", "Підтримує комфортну мінімальну автояскравість у темряві.");
        map.put("Enable power button as action button", "Кнопка живлення як кнопка дії");
        map.put("You can easily turn off the Action Button by selecting its behavior to nothing in the settings, but I still have added the toggle, whatever.", "Кнопку дії можна вимкнути в системних налаштуваннях, вибравши «Немає дії», але перемикач усе одно додано.");
        map.put("Breeno AI", "Breeno AI");
        map.put("Enable Breeno AI with Action Button, activates on holding power button for one second.", "Запуск Breeno AI кнопкою дії при утриманні кнопки живлення протягом 1 секунди.");
        map.put("Ringing Mode Vibration Sync", "Синхронізація вібрації режиму дзвінка");
        map.put("Fixes the problem where notifications randomly start vibrating with vibrate mode off.", "Виправляє проблему, коли сповіщення починають вібрувати при вимкненій вібрації.");
        map.put("How it works:\n• You hold a power button for 5 seconds — Power Menu opens.\n• Double press and hold — Action starts.", "Як це працює:\n• Утримуйте кнопку живлення 5 секунд — відкриється меню живлення.\n• Подвійне натискання та утримання — запуск дії.");
        map.put("Unlock Action Button Settings", "Розблокувати налаштування кнопки дії");
        map.put("Enables Action Button menu in ColorOS Settings.", "Вмикає меню кнопки дії в налаштуваннях ColorOS.");
        map.put("Power Hold Remapping", "Перепризначення утримання живлення");
        map.put("Triggers your chosen Action Button shortcut on hold.", "Запускає вибрану дію при утриманні кнопки.");
        map.put("Restart Required Scopes (Reboot)", "Перезавантажити потрібні процеси (Ребут)");
        map.put("Restart Required Scopes", "Перезавантаження потрібних процесів");
        map.put("Reboot Device?", "Перезавантажити пристрій?");
        map.put("A reboot is required to apply the installed module changes. Do you want to reboot now?", "Для застосування змін встановленого модуля потрібне перезавантаження. Перезавантажити зараз?");
        map.put("Restarting the system scope required for %s will reboot your device. Reboot now?", "Перезапуск системного процесу для «%s» призведе до перезавантаження пристрою. Перезавантажити зараз?");
        map.put("Delete Flashlight Module?", "Видалити модуль ліхтарика?");
        map.put("Vibration Patch (Klimt Vibration patch)", "Патч вібрації (Klimt Vibration patch)");
        map.put("Triggers SiH688x continuous buzz on incoming notification, ringtone, and alarm vibrations when ColorOS RTP waveforms are dropped.", "Вмикає безперервну вібрацію SiH688x для сповіщень, дзвінків і будильників, коли ColorOS скидає RTP-ефекти.");
        map.put("Delete Vibration Patch?", "Видалити патч вібрації?");
        map.put("Are you sure you want to delete the Klimt Vibration patch module? A reboot will be required to revert changes.", "Ви впевнені, що хочете видалити модуль Klimt Vibration patch? Для скасування змін знадобиться перезавантаження.");
        map.put("Camera version is inappropriate, install the working version from github release 5.0.2", "Невідповідна версія камери, встановіть робочу версію з релізу 5.0.2 на GitHub");
        map.put("Fun", "Розваги");
        map.put("iOS-like clock position", "Позиція годинника як в iOS");
        map.put("Shifts the clock a little upward, changes may be not noticeable at first glance. (The clock is literally moved up by few pixels, applied to all clocks)", "Трохи зміщує годинник вгору, зміни можуть бути не одразу помітними. (Годинник буквально зміщується вгору на кілька пікселів, застосовується до всіх годинників)");
        map.put("Restart required scopes", "Перезапустити потрібні області");
        map.put("Restarting required scopes...", "Перезапуск потрібних областей...");
        map.put("FPS Max unlock", "Розблокування FPS Max");
        map.put("Unlocks 144 Hz choice when high refresh rate is set. Requires a reboot if you haven't rebooted at least once since installing the app.", "Розблоковує вибір 144 Гц при високій частоті оновлення. Потрібне перезавантаження, якщо ви ще не перезавантажували пристрій після встановлення застосунку.");
        map.put("FPS Max unlock enabled", "Розблокування FPS Max увімкнено");
        map.put("FPS Max unlock disabled", "Розблокування FPS Max вимкнено");
        map.put("Apply", "Застосувати");
        map.put("Write only the series/model name without \"Xiaomi\":\n(e.g. 15T Pro, 15 Ultra, Pad 6)", "Введіть лише серію/модель без «Xiaomi»:\n(напр. 15T Pro, 15 Ultra, Pad 6)");
        map.put("e.g. 15T Pro", "напр. 15T Pro");
        map.put("Enter custom maximum zoom between %d and %d:", "Введіть максимальний зум від %d до %d:");
        map.put("Theme", "Тема");
        map.put("Light", "Світла");
        map.put("Dark", "Темна");
        map.put("Appearance & Motion", "Вигляд та анімації");
        map.put("Aurora Background", "Фон Aurora");
        map.put("Animated shader background in dark mode", "Анімований шейдерний фон у темній темі");
        map.put("Reduce Motion", "Зменшити анімації");
        map.put("Disable entrance and press scale animations", "Вимкнути анімації появи та натискання");
        map.put("Behavior & Feedback", "Поведінка та відгук");
        map.put("Haptic Feedback", "Віброідгук");
        map.put("Vibrate on button and switch interactions", "Вібрувати при натисканні кнопок і перемикачів");
        map.put("Confirm Reset", "Підтверджувати скидання");
        map.put("Ask before resetting all module settings", "Запитувати перед скиданням усіх налаштувань");
        map.put("Default Tab on Launch", "Вкладка при запуску");
        map.put("Diagnostics & Backup", "Діагностика та резервне копіювання");
        map.put("Save Hook Logs", "Зберегти логи хуків");
        map.put("Saved logs to Download/openklimt_logs.txt", "Логи збережено в Download/openklimt_logs.txt");
        map.put("Failed to save logs", "Не вдалося зберегти логи");
        map.put("Are you sure you want to reset all module settings to defaults?", "Ви впевнені, що хочете скинути всі налаштування модуля до типових?");
        map.put("Reset", "Скинути");
        map.put("Misc", "Різне");
        map.put("Gallery AI Retouch fix", "Фікс AI-ретуші в Галереї");
        map.put("Fixes third gallery page \"Create\"", "Виправляє третю сторінку Галереї «Створити»");
        map.put("Gallery AI Retouch fix enabled", "Фікс AI-ретуші в Галереї увімкнено");
        map.put("Gallery AI Retouch fix disabled", "Фікс AI-ретуші в Галереї вимкнено");
        map.put("Camera port fixes", "Фікси порту камери");
        map.put("Patches camera/HAL SELinux denials and enables in-sensor zoom (2x-4.9x) for testing.", "Виправляє відмови SELinux камери/HAL та вмикає внутрішньосенсорний зум (2x–4.9x) для тестування.");
        map.put("Camera port fixes enabled", "Фікси порту камери увімкнено");
        map.put("Camera port fixes disabled", "Фікси порту камери вимкнено");
        map.put("Port cleanup", "Очищення порту");
        map.put("Patches battery/audio/logd SELinux denials and silences vendor_touch_helper & IUrcc audit spam.", "Виправляє відмови SELinux батареї/аудіо/logd та прибирає спам аудиту vendor_touch_helper і IUrcc.");
        map.put("Port cleanup enabled", "Очищення порту увімкнено");
        map.put("Port cleanup disabled (reboot to revert SELinux)", "Очищення порту вимкнено (перезавантажте для скидання SELinux)");
        map.put("Unsupported device (Xiaomi 15T Pro / klimt required)", "Непідтримуваний пристрій (потрібен Xiaomi 15T Pro / klimt)");
        map.put("Launcher", "Лаунчер");
        map.put("SETTINGS", "НАЛАШТУВАННЯ");
        map.put("Dark folder open background", "Темний фон при відкритті папок");
        map.put("Replaces the bluish wallpaper blur tint when opening folders with a neutral dark tint.", "Замінює синюватий відтінок розмиття при відкритті папки на нейтральний темний.");
        map.put("Better Global Search", "Покращений глобальний пошук");
        map.put("Replaces the launcher search pill with a liquid-glass morphing searchbox when pulled up or tapped.", "Замінює рядок пошуку лаунчера на пошук з ефектом рідкого скла, що плавно розкривається при свайпі вгору або натисканні.");
        map.put("Auto-disable Better Global Search on reboot", "Автовимкнення пошуку при перезавантаженні");
        map.put("Safety guard: turns off Better Global Search on the next reboot to prevent launcher crash loops.", "Захист від збоїв: вимикає покращений пошук після перезавантаження, щоб уникнути циклічних вильотів лаунчера.");
        map.put("Restart Launcher", "Перезапустити лаунчер");
        map.put("Wallpaper", "Шпалери");
        map.put("Lock dynamic wallpaper time and weather.", "Фіксує час і погоду динамічних шпалер.");
        map.put("Lock time & weather", "Зафіксувати час і погоду");
        map.put("Keeps dynamic wallpapers locked to your current time and weather without changing.", "Завжди утримує динамічні шпалери на поточному часі та погоді без змін.");
        map.put("Restart Wallpaper Engine", "Перезапустити рушій шпалер");
        map.put("Wallpaper engine restarted", "Рушій шпалер перезапущено");
        map.put("Language, appearance, scopes, and backup.", "Мова, зовнішній вигляд, області та резервна копія.");
        map.put("Good night.", "На добраніч.");
        map.put("Good morning.", "Доброго ранку.");
        map.put("Good day.", "Добрий день.");
        map.put("Good afternoon.", "Добрий день.");
        map.put("Good evening.", "Добрий вечір.");
        map.put("Appearance & Behavior", "Зовнішній вигляд і поведінка");
        map.put("Aurora background", "Фон «Аврора»");
        map.put("Animated purple shader behind the main pages.", "Анімований фіолетовий шейдер на головних сторінках.");
        map.put("Auto-fix Xposed permissions", "Авто-виправлення прав Xposed");
        map.put("Ensure module preferences stay world-readable.", "Підтримує доступність налаштувань модуля для читання.");
        map.put("Haptic feedback", "Тактильний відгук");
        map.put("Vibrate subtly when toggling switches.", "Легка вібрація при перемиканні тумблерів.");
        map.put("Reduce animations", "Зменшити анімації");
        map.put("Skip cascaded entrance animations on pages.", "Вимикає каскадні анімації появи на сторінках.");
        map.put("Quick Actions & Scopes", "Швидкі дії та області");
        map.put("Fix Xposed Permissions", "Виправити права Xposed");
        map.put("Permissions fixed", "Права виправлено");
        map.put("Restart Hooked Scopes", "Перезапустити області модулів");
        map.put("Hooked scopes restarted", "Області модулів перезапущено");
        map.put("Open LSPosed Manager", "Відкрити LSPosed Manager");
        map.put("Reboot Device", "Перезавантажити пристрій");
        map.put("Backup & Reset", "Резервна копія та скидання");
        map.put("Export Settings", "Експорт налаштувань");
        map.put("Exported to Download/openklimt_backup.json", "Експортовано в Download/openklimt_backup.json");
        map.put("Export failed", "Помилка експорту");
        map.put("Import Settings", "Імпорт налаштувань");
        map.put("Settings imported", "Налаштування імпортовано");
        map.put("Backup file not found", "Файл резервної копії не знайдено");
        map.put("Reset All Settings", "Скинути всі налаштування");
        map.put("Settings reset", "Налаштування скинуто");
        map.put("Other vibration stuff", "Інша вібрація");
        for (Map.Entry<String, String> entry : ((Map<String, String>) map).entrySet()) {
            String[] strArr = TABLE.get(entry.getKey());
            if (strArr != null && strArr.length >= 4) {
                strArr[2] = entry.getValue();
            }
        }
    }

    private AppStrings() {
    }

    private static void put(String str, String str2, String str3) {
        TABLE.put(str, new String[]{str, str2, str, str3});
    }

    private static void put(String str, String str2, String str3, String str4) {
        TABLE.put(str, new String[]{str, str2, str3, str4});
    }

    public static String getLangPref(Context context) {
        if (context == null) {
            return LANG_SYSTEM;
        }
        String string = context.getSharedPreferences(PREFS_NAME, 0).getString(KEY_LANG, LANG_SYSTEM);
        return (LANG_EN.equals(string) || LANG_RU.equals(string) || LANG_UK.equals(string) || LANG_VI.equals(string)) ? string : LANG_SYSTEM;
    }

    private static String resolveSystemLang(Context context) {
        Locale locale = null;
        if (context != null && context.getResources() != null) {
            Configuration configuration = context.getResources().getConfiguration();
            locale = (Build.VERSION.SDK_INT < 24 || configuration.getLocales().isEmpty()) ? configuration.locale : configuration.getLocales().get(0);
        }
        if (locale == null) {
            locale = Locale.getDefault();
        }
        String language = locale != null ? locale.getLanguage() : "";
        if (LANG_RU.equalsIgnoreCase(language)) {
            return LANG_RU;
        }
        if (LANG_UK.equalsIgnoreCase(language)) {
            return LANG_UK;
        }
        return LANG_VI.equalsIgnoreCase(language) ? LANG_VI : LANG_EN;
    }

    public static String getLang(Context context) {
        if (context == null) {
            return LANG_EN;
        }
        String langPref = getLangPref(context);
        if (LANG_SYSTEM.equals(langPref)) {
            return resolveSystemLang(context);
        }
        return langPref;
    }

    public static void setLang(Context context, String str) {
        if (context != null) {
            if (!LANG_SYSTEM.equals(str) && !LANG_EN.equals(str) && !LANG_RU.equals(str) && !LANG_UK.equals(str) && !LANG_VI.equals(str)) {
                str = LANG_SYSTEM;
            }
            context.getSharedPreferences(PREFS_NAME, 0).edit().putString(KEY_LANG, str).apply();
        }
    }

    public static String allTerms(String str) {
        if (str == null) {
            return "";
        }
        String[] strArr = TABLE.get(str);
        return strArr != null ? strArr[0] + " " + strArr[1] + " " + strArr[2] + " " + strArr[3] : str;
    }

    public static String t(Context context, String str) {
        return tLang(getLang(context), str);
    }

    public static String tLang(String str, String str2) {
        if (str2 == null) {
            return "";
        }
        String[] strArr = TABLE.get(str2);
        if (strArr != null) {
            if (LANG_RU.equals(str)) {
                return strArr[1];
            }
            if (LANG_UK.equals(str)) {
                return strArr[2];
            }
            return LANG_VI.equals(str) ? strArr[3] : strArr[0];
        }
        return str2;
    }

    public static String getWebUiI18nJs(Context context) {
        String str;
        String lang = getLang(context);
        if (LANG_EN.equals(lang)) {
            return "";
        }
        if (LANG_RU.equals(lang)) {
            str = "{'Battery & Load':'Батарея и нагрузка','Level':'Уровень','Temperature':'Температура','Current (kernel)':'Ток (ядро)','Load average':'Load average','Uptime':'Uptime','Last Applied':'Последнее применение','Refresh':'Обновить','Apply Now':'Применить сейчас','Reboot':'Перезагрузка','Tweaks & Fixes':'Фиксы','Background Scanning':'Фоновое сканирование','OPLUS Audio Effects':'Аудио-эффекты OPLUS','Kills the retry loop of the fucked up AudioX service':'Гасит ретрай-цикл битого AudioX','Disable LE Audio':'LE Audio off','Stops the BT stack from constantly fucking against missing hardware':'BT-стек не долбится в несуществующий модуль','Battery / Background':'Батарея / фон','Disable BG Scanning':'Фоновое сканирование off','Wi-Fi & Bluetooth \"always available\" background sniffing':'Wi-Fi/Bluetooth «scanning always available»','Force Doze':'Форсировать doze','Enforce light and deep doze every single boot':'Каждый бут включать light/deep doze','Trim Doze Whitelist':'Чистить doze-whitelist','Kicks useless OPLUS bloat & updaters out of power exceptions':'Убирает OPLUS-апдейтеры из исключений','Throttle Chatty Logs':'Троттлинг лог-тегов','Shuts up spammy log tags (stops logd chewing CPU)':'Приглушает болтливые теги (CPU logd)','Extra Tweaks':'Дополнительно','Restricted Standby Bucket (space-separated package names)':'Restricted standby-bucket (пакеты через пробел)','Will destroy background notifications for these apps. Leave empty to disable.':'Ломает фоновые уведомления этим приложениям. Пусто = выкл.','Save':'Сохранить','Save & Apply':'Сохранить и применить','Module Logs':'Лог модуля','Clear':'Очистить','Status':'Статус','Settings':'Настройки','Logs':'Лог','loading…':'загрузка…','Disabled':'Выключено','Enabled':'Включено','Active':'Активен','Inactive':'Неактивен','Task Manager':'Диспетчер Задач','Sort by CPU':'По CPU','Sort by GPU':'По GPU','Sort by RAM':'По RAM'}";
        } else if (LANG_UK.equals(lang)) {
            str = "{'Battery & Load':'Батарея і навантаження','Level':'Рівень','Temperature':'Температура','Current (kernel)':'Струм (ядро)','Load average':'Load average','Uptime':'Uptime','Last Applied':'Останнє застосування','Refresh':'Оновити','Apply Now':'Застосувати зараз','Reboot':'Перезавантаження','Tweaks & Fixes':'Фікси','Background Scanning':'Фонове сканування','OPLUS Audio Effects':'Аудіо-ефекти OPLUS','Kills the retry loop of the fucked up AudioX service':'Гасить ретрай-цикл зламаного AudioX','Disable LE Audio':'LE Audio вимк.','Stops the BT stack from constantly fucking against missing hardware':'BT-стек не стукає в неіснуючий модуль','Battery / Background':'Батарея / фон','Disable BG Scanning':'Фонове сканування вимк.','Wi-Fi & Bluetooth \"always available\" background sniffing':'Wi-Fi/Bluetooth «scanning always available»','Force Doze':'Форсувати Doze','Enforce light and deep doze every single boot':'Кожного запуску вмикати light/deep Doze','Trim Doze Whitelist':'Чистити Doze-whitelist','Kicks useless OPLUS bloat & updaters out of power exceptions':'Прибирає OPLUS-апдейтеры з винятків','Throttle Chatty Logs':'Тротлінг лог-тегів','Shuts up spammy log tags (stops logd chewing CPU)':'Приглушує балакучі теги (CPU logd)','Extra Tweaks':'Додатково','Restricted Standby Bucket (space-separated package names)':'Restricted standby-bucket (пакети через пробіл)','Will destroy background notifications for these apps. Leave empty to disable.':'Ламає фонові сповіщення цим додаткам. Порожньо = вимк.','Save':'Зберегти','Save & Apply':'Зберегти і застосувати','Module Logs':'Журнал модуля','Clear':'Очистити','Status':'Статус','Settings':'Налаштування','Logs':'Журнал','loading…':'завантаження…','Disabled':'Вимкнено','Enabled':'Увімкнено','Active':'Активний','Inactive':'Неактивний','Task Manager':'Диспетчер завдань','Sort by CPU':'За CPU','Sort by GPU':'За GPU','Sort by RAM':'За RAM'}";
        } else {
            str = "{'Battery & Load':'Pin & Tải hệ thống','Level':'Mức pin','Temperature':'Nhiệt độ','Current (kernel)':'Dòng điện (kernel)','Load average':'Tải trung bình','Uptime':'Thời gian hoạt động','Last Applied':'Lần áp dụng cuối','Refresh':'Làm mới','Apply Now':'Áp dụng ngay','Reboot':'Khởi động lại','Tweaks & Fixes':'Tinh chỉnh & Sửa lỗi','Background Scanning':'Quét nền','OPLUS Audio Effects':'Hiệu ứng âm thanh OPLUS','Kills the retry loop of the fucked up AudioX service':'Ngắt vòng lặp thử lại của dịch vụ AudioX bị lỗi','Disable LE Audio':'Tắt LE Audio','Stops the BT stack from constantly fucking against missing hardware':'Ngăn Bluetooth liên tục gọi phần cứng không tồn tại','Battery / Background':'Pin / Chạy nền','Disable BG Scanning':'Tắt quét nền','Wi-Fi & Bluetooth \"always available\" background sniffing':'Quét nền Wi-Fi & Bluetooth luôn sẵn sàng','Force Doze':'Ép chế độ Doze','Enforce light and deep doze every single boot':'Bắt buộc Doze nhẹ và sâu mỗi lần khởi động','Trim Doze Whitelist':'Dọn danh sách trắng Doze','Kicks useless OPLUS bloat & updaters out of power exceptions':'Loại bỏ ứng dụng rác & cập nhật OPLUS khỏi ngoại lệ pin','Throttle Chatty Logs':'Giảm log gây ồn','Shuts up spammy log tags (stops logd chewing CPU)':'Tắt các thẻ log spam (ngăn logd ngốn CPU)','Extra Tweaks':'Tinh chỉnh bổ sung','Restricted Standby Bucket (space-separated package names)':'Restricted Standby Bucket (tên gói cách nhau bằng dấu cách)','Will destroy background notifications for these apps. Leave empty to disable.':'Sẽ chặn thông báo nền của các ứng dụng này. Để trống để tắt.','Save':'Lưu','Save & Apply':'Lưu & Áp dụng','Module Logs':'Nhật ký mô-đun','Clear':'Xóa','Status':'Trạng thái','Settings':'Cài đặt','Logs':'Nhật ký','loading…':'đang tải…','Disabled':'Đã tắt','Enabled':'Đã bật','Active':'Hoạt động','Inactive':'Không hoạt động','Task Manager':'Trình quản lý tác vụ','Sort by CPU':'Theo CPU','Sort by GPU':'Theo GPU','Sort by RAM':'Theo RAM'}";
        }
        return "(function(){var map=" + str + ";function applyI18n(){document.querySelectorAll('h2,.l,.v,.t b,.t small,.btn,.tm-chip,label,.hint,small,.chip,nav button').forEach(function(el){if(el.children&&el.children.length>0){for(var i=0;i<el.childNodes.length;i++){var cn=el.childNodes[i];if(cn.nodeType===3){var t=cn.nodeValue.trim();if(map[t])cn.nodeValue=cn.nodeValue.replace(t,map[t]);}}}else{var txt=(el.textContent||'').trim();if(map[txt])el.textContent=map[txt];}});}applyI18n();if(!window.__okI18nObs){var scheduled=false;window.__okI18nObs=new MutationObserver(function(){if(scheduled)return;scheduled=true;requestAnimationFrame(function(){scheduled=false;applyI18n();});});if(document.body)window.__okI18nObs.observe(document.body,{childList:true,subtree:true,characterData:true});}})();";
    }
}
