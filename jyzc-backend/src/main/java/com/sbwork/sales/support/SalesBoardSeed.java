package com.sbwork.sales.support;

import com.sbwork.sales.entity.SalesDeal;
import com.sbwork.sales.entity.SalesEstate;
import com.sbwork.sales.entity.SalesMaterial;
import com.sbwork.sales.persistence.SalesDealMapper;
import com.sbwork.sales.persistence.SalesEstateMapper;
import com.sbwork.sales.persistence.SalesMaterialMapper;
import com.sbwork.sales.service.SalesDealService;
import com.sbwork.sales.service.SalesMaterialService;
import org.apache.commons.lang.StringUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 把白板和展板上整理出的成交、方案、渠道、税费、流程写入数据库。
 * 已有相同主键时跳过，方便重复启动。
 */
@Component
public class SalesBoardSeed implements ApplicationRunner {

    private static final String PUBLISHED = SalesDealService.STATUS_PUBLISHED;
    private static final String SOLD = "已成交";

    @Resource
    private SalesEstateMapper salesEstateMapper;

    @Resource
    private SalesDealMapper salesDealMapper;

    @Resource
    private SalesMaterialMapper salesMaterialMapper;

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        seedDeals();
        seedMaterials();
    }

    private void seedDeals() {
        int n = 1;
        n = deal(n, "2026-10-03", "芳草园", "代卖", "116㎡", "586万", null, null);
        n = deal(n, "2026-10-05", "信达金茂府", "代卖", "110㎡", "518.6万", null, null);
        n = deal(n, "2026-10-07", "雅居乐商铺", "收购", "120㎡", "60万", "商铺", null);
        n = deal(n, "2026-10-12", "南沙东涌住宅", "收购", "102.39㎡", "86.5万", "住宅", "南沙");
        n = deal(n, "2026-10-18", "中华广场商铺", "收购", "20.8㎡", "58万", "商铺", null);
        n = deal(n, "2026-10-19", "南边路4号", "收购", "60.3㎡", "108.5万", null, null);
        n = deal(n, "2026-10-22", "中建天成1号", "收购", "78.82㎡", "255万", null, null);
        n = deal(n, "2026-10-22", "保利水沐芳华", "代卖", "103.3㎡", "103万", null, null);
        n = deal(n, "2026-11-05", "电新村", "代卖", "100㎡", "117万", null, null);
        n = deal(n, "2026-11-09", "97号大院", "代卖", "89.9㎡", "236.5万", null, null);
        n = deal(n, "2026-11-16", "映塘花园", "代卖", "80.3㎡", "167.5万", null, null);
        n = deal(n, "2026-11-19", "拾壹联园", "代卖", "72.2㎡", "125万", null, null);
        n = deal(n, "2026-11-22", "碧桂园天玺", "代卖", "102.63㎡", "163万", null, null);
        n = deal(n, "2026-11-25", "保利林海山庄", "代卖", "79㎡", "178万", null, null);
        n = deal(n, "2026-11-28", "珠九帝景", "收购", null, "730万", null, null);
        deal(n, "2026-11-30", "金道花园", "代卖", "71㎡", "115万", null, null);
    }

    private int deal(int n, String date, String name, String mode, String area, String price, String propertyType, String district) {
        String estateId = key("be", n);
        String dealId = key("bd", n);
        String text = textOf(mode, area, price);
        if (salesEstateMapper.getByKeyId(estateId) == null) {
            SalesEstate estate = new SalesEstate();
            estate.setId(estateId);
            estate.setVersion(0);
            estate.setDeleteFlag(false);
            estate.setName(name);
            estate.setDistrict(district);
            estate.setPropertyType(propertyType);
            estate.setAreaSize(area);
            estate.setBizMode(mode);
            estate.setStatus(SOLD);
            estate.setSummary(date + " " + text);
            salesEstateMapper.insert(estate);
        }
        if (salesDealMapper.getByKeyId(dealId) == null) {
            SalesDeal deal = new SalesDeal();
            deal.setId(dealId);
            deal.setVersion(0);
            deal.setDeleteFlag(false);
            deal.setEstateId(estateId);
            deal.setEstateName(name);
            deal.setDealDate(date);
            deal.setDealPrice(price);
            deal.setAreaSize(area);
            deal.setBizMode(mode);
            deal.setTitle(name + " " + mode);
            deal.setContent(text + "日期按白板「最近处置」录入，年份记为 2026 年。");
            deal.setStatus(PUBLISHED);
            salesDealMapper.insert(deal);
        }
        return n + 1;
    }

    private String textOf(String mode, String area, String price) {
        if (StringUtils.isBlank(area)) {
            return "按" + mode + "成交，成交价 " + price + "。白板没有写面积。";
        }
        return "按" + mode + "成交，建筑面积 " + area + "，成交价 " + price + "。";
    }

    private void seedMaterials() {
        int n = 1;
        n = material(n, "公司定位", "江域资产", "快速变现", "业务包括房产收购、代卖、解封、赎楼。");
        n = material(n, "处置方案", "美化代卖", "10折", "售前美化，全域推广，增加成交。周期 1 到 90 天。");
        n = material(n, "处置方案", "垫资赎楼", "10折", "结清抵押，解除查封，快速变现。周期 1 到 30 天。");
        n = material(n, "处置方案", "保底包卖", "9折", "约定底价，限时包销，省心省力。周期 1 到 30 天。");
        n = material(n, "处置方案", "资产收购", "8折", "当天打款，快速变现，落袋为安。当天完成。");
        n = material(n, "线下渠道", "安宅中介", null, null);
        n = material(n, "线下渠道", "诚家房产", null, null);
        n = material(n, "线下渠道", "宅安居房产", null, null);
        n = material(n, "线下渠道", "恒信屋业", null, null);
        n = material(n, "线下渠道", "房源通", null, null);
        n = material(n, "线下渠道", "房联平台", null, null);
        n = material(n, "线下渠道", "房信达中介", null, null);
        n = material(n, "线下渠道", "安居渠道", null, null);
        n = material(n, "线下渠道", "宅合网", null, null);
        n = material(n, "线下渠道", "房享通", null, null);
        n = material(n, "线上渠道", "线上宣传推广", "说明", "在这些平台开展线上宣传推广。");
        n = material(n, "线上渠道", "小红书", null, null);
        n = material(n, "线上渠道", "抖音", null, null);
        n = material(n, "线上渠道", "视频号", null, null);
        n = material(n, "线上渠道", "快手", null, null);
        n = material(n, "线上渠道", "视频达人", null, null);
        n = material(n, "契税", "首套，不超过140㎡", "1%", "首套且面积不超过 140㎡，契税按 1%。");
        n = material(n, "契税", "首套，超过140㎡", "1.5%", "首套且面积超过 140㎡，契税按 1.5%。");
        n = material(n, "契税", "二套，不超过140㎡", "1%", "二套且面积不超过 140㎡，契税按 1%。");
        n = material(n, "契税", "二套，超过140㎡", "2%", "二套且面积超过 140㎡，契税按 2%。");
        n = material(n, "契税", "三套及以上", "3%", "三套及以上，契税按 3%。");
        n = material(n, "个税与费用", "增值税", "满2年免征", "证未满 2 年按规定征收。证满 2 年及以上免征。");
        n = material(n, "个税与费用", "其他费用", "80元/件", "住宅登记费 80 元/件。另一项按 1% 或登费 550 元/件。");
        n = material(n, "交易流程", "房源核验", "01", "核实产权、抵押、查封状态。");
        n = material(n, "交易流程", "价格审核", "02", "确认价格、付款方式、交房时间。");
        n = material(n, "交易流程", "资格签约", "03", "核对购房资格、征信和贷款资料。");
        n = material(n, "交易流程", "资金监管", "04", "购房款进入监管，保障交易资金安全。");
        n = material(n, "交易流程", "过户缴税", "05", "办理产权过户，缴纳税费。");
        material(n, "交易流程", "交房交接", "06", "水电燃气过户，完成钥匙交接。");
    }

    private int material(int n, String category, String title, String highlight, String content) {
        String id = key("bm", n);
        if (salesMaterialMapper.getByKeyId(id) == null) {
            SalesMaterial row = new SalesMaterial();
            row.setId(id);
            row.setVersion(0);
            row.setDeleteFlag(false);
            row.setCategory(category);
            row.setTitle(title);
            row.setHighlight(highlight);
            row.setContent(content);
            row.setSortNo(n);
            row.setStatus(SalesMaterialService.STATUS_PUBLISHED);
            salesMaterialMapper.insert(row);
        }
        return n + 1;
    }

    static String key(String prefix, int n) {
        return String.format("%s%030d", prefix, n);
    }
}
