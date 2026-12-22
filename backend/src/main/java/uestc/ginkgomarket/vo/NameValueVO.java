package uestc.ginkgomarket.vo;

import lombok.Data;

/**
 * 名称-数值对，配合 ECharts 饼图/环形图的数据格式 {name, value}
 */
@Data
public class NameValueVO {

    private String name;
    private Long value;
}
