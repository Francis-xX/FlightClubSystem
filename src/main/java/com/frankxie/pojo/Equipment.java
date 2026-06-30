package com.frankxie.pojo;

/**
 * 这个类用来管理这些器材的基本信息和状态统计。
 *
 * 我在设计时把器材数量分成了三类：
 * - normalQuantity：正常可用的数量
 * - maintenanceQuantity：正在维修中的数量
 * - scrappedQuantity：已报废的数量
 *
 * 这样管理员可以清楚地知道每类器材实际可用多少，有多少在维修，
 * 也方便做资产盘点和设备更新计划。
 *
 * 器材类型（equipmentType）我设计成字符串是为了灵活性，
 * 因为器材种类繁多，用枚举不太现实，而且可能随时引进新类型的器材。
 */
public class Equipment {

    // 器材ID，主键，自增
    private Integer equipmentId;
    // 器材名称，比如"商用跑步机"、"可调节哑铃"
    private String equipmentName;
    // 器材类型/分类，比如"有氧器材"、"力量器材"、"自由重量"、"辅助器材"
    private String equipmentType;
    // 正常可用的数量
    private Integer normalQuantity;
    // 维修中的数量
    private Integer maintenanceQuantity;
    // 已报废的数量
    private Integer scrappedQuantity;
    // 存放位置，比如"一楼有氧区"、"二楼力量区"
    private String equipmentLocation;
    // 采购日期，用于资产管理和折旧计算
    private String equipmentPurchaseDate;
    // 器材备注，可以记录品牌、型号、保修期等
    private String equipmentNotes;
    // 其他补充信息
    private String equipmentMessage;

    public Equipment() {
    }

    /**
     * 全参构造器，用于创建完整的器材信息
     */
    public Equipment(Integer equipmentId, String equipmentName, String equipmentType,
            Integer normalQuantity, Integer maintenanceQuantity, Integer scrappedQuantity,
            String equipmentLocation, String equipmentPurchaseDate,
            String equipmentNotes, String equipmentMessage) {
        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.equipmentType = equipmentType;
        this.normalQuantity = normalQuantity;
        this.maintenanceQuantity = maintenanceQuantity;
        this.scrappedQuantity = scrappedQuantity;
        this.equipmentLocation = equipmentLocation;
        this.equipmentPurchaseDate = equipmentPurchaseDate;
        this.equipmentNotes = equipmentNotes;
        this.equipmentMessage = equipmentMessage;
    }

    // ==================== Getter / Setter ====================

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getEquipmentType() {
        return equipmentType;
    }

    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType;
    }

    public Integer getNormalQuantity() {
        return normalQuantity;
    }

    public void setNormalQuantity(Integer normalQuantity) {
        this.normalQuantity = normalQuantity;
    }

    public Integer getMaintenanceQuantity() {
        return maintenanceQuantity;
    }

    public void setMaintenanceQuantity(Integer maintenanceQuantity) {
        this.maintenanceQuantity = maintenanceQuantity;
    }

    public Integer getScrappedQuantity() {
        return scrappedQuantity;
    }

    public void setScrappedQuantity(Integer scrappedQuantity) {
        this.scrappedQuantity = scrappedQuantity;
    }

    public String getEquipmentLocation() {
        return equipmentLocation;
    }

    public void setEquipmentLocation(String equipmentLocation) {
        this.equipmentLocation = equipmentLocation;
    }

    public String getEquipmentPurchaseDate() {
        return equipmentPurchaseDate;
    }

    public void setEquipmentPurchaseDate(String equipmentPurchaseDate) {
        this.equipmentPurchaseDate = equipmentPurchaseDate;
    }

    public String getEquipmentNotes() {
        return equipmentNotes;
    }

    public void setEquipmentNotes(String equipmentNotes) {
        this.equipmentNotes = equipmentNotes;
    }

    public String getEquipmentMessage() {
        return equipmentMessage;
    }

    public void setEquipmentMessage(String equipmentMessage) {
        this.equipmentMessage = equipmentMessage;
    }

    /**
     * 计算该器材的总数量（正常 + 维修中 + 已报废）。
     * 这是一个计算属性，不存在数据库中，用于前端展示和报表统计。
     */
    public Integer getTotalQuantity() {
        int normal = normalQuantity != null ? normalQuantity : 0;
        int maintenance = maintenanceQuantity != null ? maintenanceQuantity : 0;
        int scrapped = scrappedQuantity != null ? scrappedQuantity : 0;
        return normal + maintenance + scrapped;
    }

    @Override
    public String toString() {
        return "Equipment{" +
                "equipmentId=" + equipmentId +
                ", equipmentName='" + equipmentName + '\'' +
                ", equipmentType='" + equipmentType + '\'' +
                ", normalQuantity=" + normalQuantity +
                ", maintenanceQuantity=" + maintenanceQuantity +
                ", scrappedQuantity=" + scrappedQuantity +
                ", equipmentLocation='" + equipmentLocation + '\'' +
                ", equipmentPurchaseDate='" + equipmentPurchaseDate + '\'' +
                ", equipmentNotes='" + equipmentNotes + '\'' +
                ", equipmentMessage='" + equipmentMessage + '\'' +
                '}';
    }
}
