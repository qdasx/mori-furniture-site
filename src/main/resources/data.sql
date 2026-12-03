-- ============================================================
-- MORI 家具 初始化数据
-- 使用 MERGE 保证可重复执行（幂等），重启不会重复插入
-- ============================================================

-- ---------- 分类 ----------
MERGE INTO category (id, name, slug, sort_order, cover_image) KEY(id) VALUES
(1, '沙发', 'sofa', 1, '/images/v2/hero.webp'),
(2, '椅子', 'chair', 2, '/images/v2/chair.webp'),
(3, '桌子', 'table', 3, '/images/v2/dining.webp'),
(4, '柜子', 'cabinet', 4, '/images/v2/banner.webp'),
(5, '床', 'bed', 5, '/images/v2/bedroom.webp');

-- ---------- 产品 ----------
MERGE INTO product (id, name, category_id, price, material, dimension_text, description, cover_image, featured, sort_order, created_at) KEY(id) VALUES
(1, '云舒三人布艺沙发', 1, 6880.00, '棉麻混纺 · 灰米色 · 可拆洗', '2200 × 950 × 780 mm',
 '坐深够，靠背微微后仰，整个下午陷进去都不想起来。面料做了防泼水处理，家里有猫也能安心。',
 '/images/v2/hero.webp', TRUE, 1, CURRENT_TIMESTAMP),

(2, '微光模块双人沙发', 1, 4280.00, '羊毛混纺 · 焦糖色', '1620 × 880 × 760 mm',
 '座垫可单独拆开当脚凳，小客厅靠墙放，视觉上薄一层。腿是黑胡桃，能看见木纹。',
 '/images/v2/hero.webp', FALSE, 2, CURRENT_TIMESTAMP),

(3, '弧光实木餐椅', 2, 1080.00, '白蜡木 · 原木色 · 三年质保', '455 × 520 × 800 mm',
 '椅背的弧度是一毫米一毫米调出来的，坐骨的位置刚好落在受力点上。连坐十年也不会吱呀。',
 '/images/v2/chair.webp', TRUE, 3, CURRENT_TIMESTAMP),

(4, '拾穗藤编靠椅', 2, 860.00, '藤编 · 白蜡木骨架', '470 × 560 × 780 mm',
 '老藤编工艺，手工十字收边。夏天不粘背，冬天垫个抱枕刚好。每把藤色略有深浅。',
 '/images/v2/dining.webp', FALSE, 4, CURRENT_TIMESTAMP),

(5, '山脊胡桃木餐桌', 3, 9600.00, '北美黑胡桃 · 奥克榄木内芯', '1800 × 900 × 750 mm',
 '桌面整板对拼山纹，宽边倒圆。六人吃饭，八人挤一挤也坐得下。',
 '/images/v2/dining.webp', TRUE, 5, CURRENT_TIMESTAMP),

(6, '素几白橡边几', 3, 1580.00, '白橡木 · 开放漆', '450 × 450 × 520 mm',
 '沙发扶手上的那杯茶，终于有了落脚的地方。抽屉是榫卯的，抽开很轻。',
 '/images/v2/detail-2.webp', FALSE, 6, CURRENT_TIMESTAMP),

(7, '叙白实木餐边柜', 4, 5200.00, '橡木 · 烤漆白', '1500 × 420 × 820 mm',
 '上面收纳茶具、下面囤米面粮油。门板是长虹玻璃，看得见内里，又不会全露出来。',
 '/images/v2/banner.webp', TRUE, 7, CURRENT_TIMESTAMP),

(8, '长物两门电视柜', 4, 3980.00, '白蜡木 · 竖纹拉手', '1600 × 400 × 450 mm',
 '线缆孔开在背板底部，柜面只留遥控器和绿植。两门内各有一块活动层板。',
 '/images/v2/detail-1.webp', FALSE, 8, CURRENT_TIMESTAMP),

(9, '枕山白蜡木床架', 5, 8200.00, '白蜡木 · 天然木蜡油', '1800 × 2000 mm',
 '排骨架承重按两人加一只大型犬设计的。床头齐平，不加床笠也不翘边。',
 '/images/v2/bedroom.webp', TRUE, 9, CURRENT_TIMESTAMP),

(10, '栖迟软包双人床', 5, 11800.00, '棉麻软包 · 实木框架', '1500 × 2000 mm',
 '床头是整块软包，靠上去不硌后脑勺。床尾做了圆角，起夜绊到也是软的。',
 '/images/v2/bedroom.webp', TRUE, 10, CURRENT_TIMESTAMP),

(11, '归野单人休闲椅', 2, 2400.00, '黑胡桃 · 头层牛皮坐垫', '680 × 760 × 780 mm',
 '阳台转角放一把，配一张脚踏。皮面用久了会养出你自己的颜色。',
 '/images/v2/chair.webp', FALSE, 11, CURRENT_TIMESTAMP),

(12, '木格三抽斗柜', 4, 2680.00, '白蜡木 · 木格栅门', '800 × 400 × 1000 mm',
 '上面三抽放小物，下面柜门是木格栅，透气不闷。搬过两次家，榫头没松过。',
 '/images/v2/banner.webp', FALSE, 12, CURRENT_TIMESTAMP);

-- ---------- 首页轮播图 ----------
MERGE INTO banner (id, title, subtitle, image_url, link_url, sort_order, active) KEY(id) VALUES
(1, '云舒沙发 · 春夏新色', '雾霾蓝与燕麦色，现货可发', '/images/v2/hero.webp', '/product/1', 1, TRUE),
(2, '山脊餐桌 · 整板对拼', '一张桌子的树木记忆', '/images/v2/dining.webp', '/product/5', 2, TRUE),
(3, '枕山床架 · 到店试睡', '宁波门店预约试躺', '/images/v2/bedroom.webp', '/product/9', 3, TRUE);

-- ---------- 默认站点设置（key-value） ----------
MERGE INTO site_setting (setting_key, setting_value) KEY(setting_key) VALUES
('site_name', 'MORI 家具'),
('site_logo_text', 'MORI 家具'),
('hero_slogan', CONCAT('木作 · 日常', CHR(10), '一把椅子，用一个十年回答')),
('story_title', '关于一把椅子的十年'),
('story_content', CONCAT('2016 年我们在宁波湾的一间车库里开始做椅子。', CHR(10),
  '没有投资，没有展厅，只有一台带锯和两把刨子。', CHR(10),
  '到今天，店里卖得最好的仍是那一把弧光餐椅——', CHR(10),
  '它没有变，变的是坐在它上面的人。')),
('site_url', 'https://mori-furniture.cn'),
('currency_rate', '7.2'),
('currency_symbol', '$'),
('wallpaper_home', '/images/v2/hero.webp'),
('wallpaper_products', '/images/v2/dining.webp'),
('wallpaper_about', '/images/v2/bedroom.webp'),
('wallpaper_contact', '/images/v2/banner.webp'),
('footer_address', '浙江省宁波市北仑区柴桥街道 88 号 · MORI 工坊'),
('footer_phone', '0574-8888 6666'),
('footer_email', 'hello@mori-furniture.cn'),
('footer_icp', '浙ICP备2026000000号-1');