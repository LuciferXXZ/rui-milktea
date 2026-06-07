package com.auth;

import com.auth.entity.Category;
import com.auth.entity.Product;
import com.auth.mapper.CategoryMapper;
import com.auth.mapper.ProductMapper;
import com.auth.service.StockInitializer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
@MapperScan("com.auth.mapper")
public class AuthApplication {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private StockInitializer stockInitializer;

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }

    @Bean
    CommandLineRunner initData() {
        return args -> {
            // Initialize categories
            initCategories();

            // Initialize products
            if (productMapper.selectCount(null) == 0) {
                initProducts();
            }

            // Initialize Redis stock for all products (after seeding)
            stockInitializer.initializeStock();

            System.out.println("Rui Tea Shop 数据初始化完成");
        };
    }

    private void initCategories() {
        if (categoryMapper.selectCount(null) == 0) {
            Category[] categories = {
                    createCategory("classic", "经典系列", "🧋", "经典系列，包含多种口味选择", 1),
                    createCategory("fruit", "果茶系列", "🍹", "果茶系列，包含多种口味选择", 2),
                    createCategory("tea", "茶饮系列", "🍵", "茶饮系列，包含多种口味选择", 3),
                    createCategory("premium", "特色系列", "🌟", "特色系列，包含多种口味选择", 4),
                    createCategory("coffee", "咖啡系列", "☕", "咖啡系列，包含多种口味选择", 5),
                    createCategory("hot", "热饮系列", "🔥", "热饮系列，包含多种口味选择", 6),
                    createCategory("special", "特调系列", "🎯", "特调系列，包含多种口味选择", 7)
            };

            for (Category category : categories) {
                categoryMapper.insert(category);
            }
            System.out.println("分类数据初始化完成，共添加 " + categories.length + " 个分类");
        }
    }

    private Category createCategory(String name, String displayName, String icon, String description, int sortOrder) {
        Category category = new Category();
        category.setName(name);
        category.setDisplayName(displayName);
        category.setIcon(icon);
        category.setDescription(description);
        category.setSortOrder(sortOrder);
        category.setIsActive(1);
        return category;
    }

    private void initProducts() {
        // Get categories
        Category classicCat = getCategoryByName("classic");
        Category fruitCat = getCategoryByName("fruit");
        Category teaCat = getCategoryByName("tea");
        Category premiumCat = getCategoryByName("premium");
        Category coffeeCat = getCategoryByName("coffee");
        Category hotCat = getCategoryByName("hot");
        Category specialCat = getCategoryByName("special");

        Product[] products = {
                createProduct("经典珍珠奶茶", "香浓奶茶搭配Q弹珍珠，经典美味", new BigDecimal("18.00"), classicCat, "🧋", "经典,珍珠,奶茶"),
                createProduct("冰爽芒果波波茶", "新鲜芒果果肉搭配Q弹波波，冰爽解渴", new BigDecimal("22.00"), fruitCat, "🥭", "芒果,波波,冰爽"),
                createProduct("暖心红糖姜茶", "红糖与老姜的完美结合，温暖香甜，驱寒暖胃", new BigDecimal("16.00"), hotCat, "☕", "红糖,姜茶,暖饮"),
                createProduct("芝士奶盖草莓", "香甜草莓与香浓奶茶，搭配绵密芝士奶盖", new BigDecimal("25.00"), premiumCat, "🍓", "芝士,草莓,奶盖"),
                createProduct("提神咖啡奶茶", "咖啡与奶茶的完美融合，香浓提神，口感顺滑", new BigDecimal("20.00"), coffeeCat, "☕", "咖啡,提神,奶茶"),
                createProduct("薰衣草奶茶", "淡淡薰衣草香与奶茶结合，香甜舒缓，帮助放松", new BigDecimal("19.00"), specialCat, "🌿", "薰衣草,舒缓,放松"),
                createProduct("黑糖珍珠鲜奶", "香浓鲜奶与焦香黑糖珍珠，甜而不腻，口感丰富", new BigDecimal("21.00"), classicCat, "🥛", "黑糖,珍珠,鲜奶"),
                createProduct("百香果绿茶", "新鲜百香果搭配清香绿茶，酸甜清爽，果香四溢", new BigDecimal("17.00"), fruitCat, "🍹", "百香果,绿茶,清爽"),
                createProduct("四季春茶", "清香四季春茶，茶味醇厚，回甘清甜", new BigDecimal("15.00"), teaCat, "🍵", "四季春,茶香,清淡"),
                createProduct("冰爽柠檬茶", "新鲜柠檬搭配绿茶，酸甜清爽", new BigDecimal("16.00"), fruitCat, "🍋", "柠檬,清爽,冰爽"),
                createProduct("芝士奶盖绿茶", "清香绿茶搭配绵密芝士奶盖", new BigDecimal("23.00"), premiumCat, "🍵", "芝士,奶盖,绿茶"),
                createProduct("草莓多多", "新鲜草莓果肉，酸甜可口", new BigDecimal("24.00"), fruitCat, "🍓", "草莓,果茶,多多"),
                createProduct("芋圆奶茶", "香浓奶茶搭配软糯芋圆", new BigDecimal("19.00"), classicCat, "🍠", "芋圆,奶茶,软糯"),
                createProduct("红豆奶茶", "经典红豆与奶茶的完美结合", new BigDecimal("18.00"), classicCat, "❤️", "红豆,奶茶,经典"),
                createProduct("布丁奶茶", "滑嫩布丁与香浓奶茶", new BigDecimal("20.00"), classicCat, "🍮", "布丁,奶茶,滑嫩"),
                createProduct("椰果奶茶", "Q弹椰果搭配香浓奶茶", new BigDecimal("17.00"), classicCat, "🥥", "椰果,奶茶,Q弹"),
                createProduct("仙草冻奶茶", "清爽仙草冻与奶茶结合", new BigDecimal("18.00"), classicCat, "🌿", "仙草,奶茶,清爽"),
                createProduct("抹茶拿铁", "日式抹茶与香浓拿铁", new BigDecimal("22.00"), premiumCat, "🍵", "抹茶,拿铁,日式"),
                createProduct("巧克力奶茶", "浓郁巧克力与香浓奶茶", new BigDecimal("21.00"), premiumCat, "🍫", "巧克力,奶茶,浓郁"),
                createProduct("芋泥波波茶", "香浓芋泥搭配Q弹波波", new BigDecimal("23.00"), premiumCat, "🍠", "芋泥,波波,香浓"),
                createProduct("葡萄多多", "新鲜葡萄果肉，清爽可口", new BigDecimal("22.00"), fruitCat, "🍇", "葡萄,果茶,多多"),
                createProduct("桃子乌龙茶", "香甜桃子与清香乌龙茶", new BigDecimal("19.00"), teaCat, "🍑", "桃子,乌龙,果茶"),

                // New products - 经典系列
                createProduct("焦糖珍珠奶茶", "焦糖风味搭配Q弹珍珠，甜而不腻", new BigDecimal("19.00"), classicCat, "🍯", "焦糖,珍珠,奶茶"),
                createProduct("奥利奥奶茶", "奥利奥饼干碎融入香浓奶茶", new BigDecimal("21.00"), classicCat, "🍪", "奥利奥,奶茶,浓郁"),
                createProduct("琥珀珍珠奶茶", "琥珀色珍珠搭配浓郁奶茶", new BigDecimal("18.00"), classicCat, "🟤", "珍珠,奶茶,琥珀"),
                createProduct("三拼奶茶", "珍珠、椰果、布丁三种小料一次满足", new BigDecimal("22.00"), classicCat, "🥤", "珍珠,椰果,布丁,三拼"),
                createProduct("椰奶珍珠", "浓郁椰奶搭配黑糖珍珠", new BigDecimal("20.00"), classicCat, "🥥", "椰奶,珍珠,香甜"),
                createProduct("黑钻奶茶", "黑糖冻与奶茶的完美搭配", new BigDecimal("18.00"), classicCat, "🖤", "黑糖,奶茶,果冻"),
                // New products - 果茶系列
                createProduct("杨枝甘露", "经典港式甜品变身饮品，芒果西柚椰奶完美搭配", new BigDecimal("24.00"), fruitCat, "🥭", "芒果,西柚,椰奶,经典"),
                createProduct("满杯红柚", "满满新鲜红柚果肉，酸甜清爽", new BigDecimal("23.00"), fruitCat, "🍊", "红柚,果肉,清爽"),
                createProduct("金桔柠檬茶", "金桔与柠檬的酸甜碰撞", new BigDecimal("15.00"), fruitCat, "🍋", "金桔,柠檬,清爽"),
                createProduct("西瓜啵啵", "新鲜西瓜配Q弹啵啵，夏日必饮", new BigDecimal("18.00"), fruitCat, "🍉", "西瓜,啵啵,夏日"),
                createProduct("荔枝多多", "清甜荔枝果肉，还原岭南风味", new BigDecimal("23.00"), fruitCat, "🫐", "荔枝,果肉,清甜"),
                createProduct("奇异果波波", "新西兰奇异果搭配Q弹波波", new BigDecimal("22.00"), fruitCat, "🥝", "奇异果,波波,维C"),
                createProduct("芒果西番莲", "芒果与百香果的热带风情碰撞", new BigDecimal("21.00"), fruitCat, "🥭", "芒果,百香果,热带"),
                createProduct("凤梨四季春", "台湾凤梨搭配清香四季春茶", new BigDecimal("20.00"), fruitCat, "🍍", "凤梨,四季春,台湾"),
                createProduct("橙香茉莉", "鲜橙与茉莉绿茶的清新组合", new BigDecimal("19.00"), fruitCat, "🍊", "橙子,茉莉,绿茶"),
                createProduct("多肉葡萄", "手剥葡萄果肉搭配芝士奶盖", new BigDecimal("26.00"), fruitCat, "🍇", "葡萄,芝士,奶盖"),
                // New products - 茶饮系列
                createProduct("茉莉绿茶", "清新茉莉花香与绿茶底，清雅回甘", new BigDecimal("14.00"), teaCat, "🌸", "茉莉,绿茶,花香"),
                createProduct("乌龙玛奇朵", "台湾高山乌龙茶搭配芝士奶盖", new BigDecimal("20.00"), teaCat, "🍵", "乌龙,奶盖,芝士"),
                createProduct("铁观音奶茶", "安溪铁观音与鲜奶的醇厚融合", new BigDecimal("19.00"), teaCat, "🍂", "铁观音,奶茶,醇厚"),
                createProduct("桂花乌龙", "桂花清香与炭焙乌龙的完美组合", new BigDecimal("17.00"), teaCat, "🌼", "桂花,乌龙,清香"),
                createProduct("白桃乌龙", "日本白桃与台湾乌龙的香甜邂逅", new BigDecimal("21.00"), teaCat, "🍑", "白桃,乌龙,日式"),
                createProduct("龙井奶绿", "西湖龙井绿茶搭配鲜奶", new BigDecimal("22.00"), teaCat, "🍃", "龙井,奶绿,鲜爽"),
                createProduct("大红袍奶茶", "武夷山大红袍与鲜奶的岩韵奶茶", new BigDecimal("24.00"), teaCat, "🪨", "大红袍,奶茶,岩韵"),
                // New products - 特色系列
                createProduct("芒果芝士奶盖", "浓郁芒果冰沙配绵密芝士奶盖", new BigDecimal("25.00"), premiumCat, "🥭", "芒果,芝士,奶盖,冰沙"),
                createProduct("黑糖波波鲜奶", "手工黑糖挂壁搭配Q弹波波珍珠", new BigDecimal("23.00"), premiumCat, "🐻", "黑糖,波波,鲜奶,网红"),
                createProduct("焦糖玛奇朵", "意式浓缩与焦糖的甜蜜层次", new BigDecimal("23.00"), premiumCat, "☕", "焦糖,咖啡,玛奇朵"),
                createProduct("奥利奥芝士奶茶", "奥利奥碎搭配芝士奶盖奶茶", new BigDecimal("24.00"), premiumCat, "🍪", "奥利奥,芝士,奶茶"),
                createProduct("杨枝甘露冰冰茶", "杨枝甘露升级版，芒果冰沙加西米", new BigDecimal("26.00"), premiumCat, "🧊", "杨枝甘露,冰沙,西米"),
                createProduct("提拉米苏奶茶", "意式提拉米苏风味的创意奶茶", new BigDecimal("25.00"), premiumCat, "🍰", "提拉米苏,创意,甜品"),
                createProduct("雪顶咖啡奶茶", "冰淇淋与咖啡奶茶的冰火组合", new BigDecimal("24.00"), premiumCat, "🍦", "冰淇淋,咖啡,雪顶"),
                createProduct("牛油果奶昔", "新鲜牛油果与酸奶的细腻奶昔", new BigDecimal("25.00"), premiumCat, "🥑", "牛油果,酸奶,健康"),
                // New products - 咖啡系列
                createProduct("生椰拿铁", "新鲜椰乳搭配意式浓缩咖啡", new BigDecimal("22.00"), coffeeCat, "🥥", "椰乳,拿铁,生椰"),
                createProduct("鸳鸯奶茶", "港式经典，咖啡与奶茶的黄金比例", new BigDecimal("20.00"), coffeeCat, "☕", "鸳鸯,咖啡,港式"),
                createProduct("榛果拿铁", "榛果风味搭配顺滑拿铁", new BigDecimal("23.00"), coffeeCat, "🌰", "榛果,拿铁,坚果"),
                createProduct("摩卡奶茶", "巧克力咖啡与奶茶的三重享受", new BigDecimal("22.00"), coffeeCat, "🍫", "摩卡,咖啡,巧克力"),
                createProduct("焦糖拿铁", "焦糖与咖啡的经典搭配", new BigDecimal("21.00"), coffeeCat, "🍯", "焦糖,拿铁,经典"),
                // New products - 热饮系列
                createProduct("蜂蜜柚子茶", "韩国进口柚子酱搭配蜂蜜，清爽养生", new BigDecimal("16.00"), hotCat, "🍯", "蜂蜜,柚子,养生"),
                createProduct("桂圆红枣茶", "古法熬制桂圆红枣，暖宫补气", new BigDecimal("17.00"), hotCat, "🫘", "桂圆,红枣,养生,暖宫"),
                createProduct("燕麦牛奶", "澳洲燕麦搭配鲜牛奶，健康暖饮", new BigDecimal("18.00"), hotCat, "🥛", "燕麦,牛奶,健康"),
                createProduct("黑芝麻糊奶茶", "醇香黑芝麻糊与奶茶的创新融合", new BigDecimal("19.00"), hotCat, "⚫", "黑芝麻,养生,浓香"),
                createProduct("姜汁撞奶", "老姜汁与鲜奶的经典广式甜品饮品", new BigDecimal("18.00"), hotCat, "🫚", "姜汁,牛奶,广式"),
                // New products - 特调系列
                createProduct("玫瑰奶茶", "保加利亚玫瑰花瓣与丝滑奶茶", new BigDecimal("21.00"), specialCat, "🌹", "玫瑰,花香,浪漫"),
                createProduct("桂花酒酿奶茶", "江南桂花与酒酿的创意特调", new BigDecimal("20.00"), specialCat, "🌼", "桂花,酒酿,创意"),
                createProduct("薄荷巧克力奶茶", "清凉薄荷与浓郁巧克力的冰爽组合", new BigDecimal("20.00"), specialCat, "🌿", "薄荷,巧克力,冰爽"),
                createProduct("紫薯奶茶", "紫薯泥与鲜奶茶的梦幻紫色", new BigDecimal("19.00"), specialCat, "🍠", "紫薯,奶茶,天然"),
                createProduct("南瓜拿铁", "秋冬限定，南瓜泥与拿铁的暖心组合", new BigDecimal("22.00"), specialCat, "🎃", "南瓜,拿铁,季节限定"),
                createProduct("栗子奶茶", "软糯栗子泥与奶茶的秋冬特调", new BigDecimal("23.00"), specialCat, "🌰", "栗子,奶茶,秋冬")
        };

        for (Product product : products) {
            productMapper.insert(product);
        }

        System.out.println("商品数据初始化完成，共添加 " + products.length + " 个商品");
    }

    private Category getCategoryByName(String name) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Category> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("name", name);
        return categoryMapper.selectOne(wrapper);
    }

    private Product createProduct(String name, String description, BigDecimal price,
                                   Category category, String emoji, String tags) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategoryId(category != null ? category.getId() : null);
        product.setCategory(category != null ? category.getName() : "");
        product.setEmoji(emoji);
        product.setTags(tags);
        product.setIsAvailable(1);
        product.setIsSeasonal(0);
        product.setImageUrl("/images/" + name + ".jpg");
        product.setSortOrder(0);
        return product;
    }
}
