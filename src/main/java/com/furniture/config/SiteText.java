package com.furniture.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * English display text for the public site.
 * The Chinese originals stay untouched in the database; templates look up an
 * English value first and fall back to the stored value.
 */
@ControllerAdvice
public class SiteText {

    private static final Map<String, String> NAMES = new LinkedHashMap<>();
    private static final Map<String, String> DESCS = new LinkedHashMap<>();
    private static final Map<String, String> MATERIALS = new LinkedHashMap<>();
    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();

    static {
        NAMES.put("云舒三人布艺沙发", "Cloud 3-Seat Fabric Sofa");
        NAMES.put("微光模块双人沙发", "Glimmer Modular 2-Seat Sofa");
        NAMES.put("弧光实木餐椅", "Arc Solid Oak Dining Chair");
        NAMES.put("拾穗藤编靠椅", "Glean Rattan Lounge Chair");
        NAMES.put("山脊胡桃木餐桌", "Ridge Walnut Dining Table");
        NAMES.put("素几白橡边几", "Plain White Oak Side Table");
        NAMES.put("叙白实木餐边柜", "Ivory Oak Sideboard");
        NAMES.put("长物两门电视柜", "Longform Media Cabinet");
        NAMES.put("枕山白蜡木床架", "Hill Ash Bed Frame");
        NAMES.put("栖迟软包双人床", "Nest Upholstered Double Bed");
        NAMES.put("归野单人休闲椅", "Wilderness Leather Lounge Chair");
        NAMES.put("木格三抽斗柜", "Lattice 3-Drawer Cabinet");

        DESCS.put("云舒三人布艺沙发",
                "A deep, low-slung three-seater in a cotton-linen blend. Removable covers, solid ash frame, hand-finished joints.");
        DESCS.put("微光模块双人沙发",
                "A modular two-seater in a wool blend, designed to grow with the room. Cushions are reversible and replaceable.");
        DESCS.put("弧光实木餐椅",
                "Our first chair and still our bestseller. Steam-bent back, solid oak frame, finished by hand with natural oil.");
        DESCS.put("拾穗藤编靠椅",
                "Hand-woven rattan seat on a light ash frame. Light enough to move from the dining table to the window.");
        DESCS.put("山脊胡桃木餐桌",
                "North American black walnut over an oak core, with a hand-oiled finish that deepens with use.");
        DESCS.put("素几白橡边几",
                "A quiet little table in white oak with an open-pore finish; sized to sit beside a sofa or a bed.");
        DESCS.put("叙白实木餐边柜",
                "Two doors and four drawers in white oak with dovetail joints and a soft painted finish.");
        DESCS.put("长物两门电视柜",
                "A low two-door cabinet in ash with vertical-grain pulls and adjustable shelving inside.");
        DESCS.put("枕山白蜡木床架",
                "A solid ash bed frame finished with natural wood wax oil, sized for standard double mattresses.");
        DESCS.put("栖迟软包双人床",
                "An upholstered double bed with a channel-stitched headboard in a soft, stain-resistant weave.");
        DESCS.put("归野单人休闲椅",
                "A black walnut lounge chair with a top-grain leather seat, built for long evenings and low light.");
        DESCS.put("木格三抽斗柜",
                "Three drawers behind slatted ash doors, with adjustable shelves for records, linen or tools.");

        MATERIALS.put("棉麻混纺 · 灰米色 · 可拆洗", "Cotton-linen blend · Grey-beige · Removable covers");
        MATERIALS.put("羊毛混纺 · 焦糖色", "Wool blend · Caramel");
        MATERIALS.put("白蜡木 · 原木色 · 三年质保", "Ash · Natural · Three-year warranty");
        MATERIALS.put("藤编 · 白蜡木骨架", "Rattan weave · Ash frame");
        MATERIALS.put("北美黑胡桃 · 奥克榄木内芯", "North American walnut · Oak core");
        MATERIALS.put("白橡木 · 开放漆", "White oak · Open-pore finish");
        MATERIALS.put("橡木 · 烤漆白", "Oak · Lacquered white");
        MATERIALS.put("白蜡木 · 竖纹拉手", "Ash · Vertical-grain pull");
        MATERIALS.put("白蜡木 · 天然木蜡油", "Ash · Natural wax oil");
        MATERIALS.put("棉麻软包 · 实木框架", "Cotton-linen upholstery · Solid wood frame");
        MATERIALS.put("黑胡桃 · 头层牛皮坐垫", "Black walnut · Top-grain leather seat");
        MATERIALS.put("白蜡木 · 木格栅门", "Ash · Slatted doors");

        CATEGORIES.put("沙发", "Sofa");
        CATEGORIES.put("椅子", "Chair");
        CATEGORIES.put("桌子", "Table");
        CATEGORIES.put("柜子", "Cabinet");
        CATEGORIES.put("床", "Bed");
    }

    @ModelAttribute("enName")
    public Map<String, String> enName() {
        return NAMES;
    }

    /** English name for a stored (Chinese) product name, or the original. */
    public static String name(String stored) {
        if (stored == null) {
            return "";
        }
        return NAMES.getOrDefault(stored, stored);
    }

    /** English material text for a stored (Chinese) material string. */
    public static String material(String stored) {
        if (stored == null) {
            return "";
        }
        return MATERIALS.getOrDefault(stored, stored);
    }

    @ModelAttribute("enDesc")
    public Map<String, String> enDesc() {
        return DESCS;
    }

    @ModelAttribute("enMaterial")
    public Map<String, String> enMaterial() {
        return MATERIALS;
    }

    @ModelAttribute("enCategory")
    public Map<String, String> enCategory() {
        return CATEGORIES;
    }

    @ModelAttribute("enSiteName")
    public String enSiteName() {
        return "MORI";
    }

    @ModelAttribute("enStoryTitle")
    public String enStoryTitle() {
        return "Ten years, one chair";
    }

    @ModelAttribute("enStory")
    public String enStory() {
        return "We started making chairs in 2016, in a garage by the Ningbo waterfront. "
                + "No investors, no showroom, just a bandsaw and two planes. "
                + "The chair we sell most is still the Arc dining chair; the chair has not changed. "
                + "The people sitting on it have.";
    }

    @ModelAttribute("enAddress")
    public String enAddress() {
        return "No. 88 Caiqiao Street, Beilun, Ningbo, China · MORI Workshop";
    }

    @ModelAttribute("enPhone")
    public String enPhone() {
        return "+86 574 8888 6666";
    }
}
