package com.jlg.gateway.wholegoods.dto.bom;

import java.util.Map;

/**
 * Represents a single row from the flat BOM data.
 */
public class BomRowDTO {

    private String l8Srln;   // Top-level identifier (level 1)
    private String l8Citm;   // Level 2 component
    private String l8Cin1;   // Level 3 component
    private String l8Cin3;   // Level 4 component
    private String l8Cin4;   // Level 5 component (deepest)
    private String l8Desc;   // Description (for l8Citm level)
    private String l8Iqty;   // Quantity (for l8Citm level)
    private String l8Uoms;   // Unit of measure

    // Level-specific descriptions
    private String l8Itd1;   // Description for level 3 (l8Cin1)
    private String l8Itd3;   // Description for level 4 (l8Cin3)
    private String l8Itd4;   // Description for level 5 (l8Cin4)

    // Level-specific quantities
    private String l8Qty1;   // Quantity for level 3 (l8Cin1)
    private String l8Qty3;   // Quantity for level 4 (l8Cin3)
    private String l8Qty4;   // Quantity for level 5 (l8Cin4)

    public BomRowDTO() {
    }

    public static BomRowDTO fromMap(Map<String, Object> map) {
        BomRowDTO row = new BomRowDTO();
        row.setL8Srln(getStringValue(map, "L8SRLN"));
        row.setL8Citm(getStringValue(map, "L8CITM"));
        row.setL8Cin1(getStringValue(map, "L8CIN1"));
        row.setL8Cin3(getStringValue(map, "L8CIN3"));
        row.setL8Cin4(getStringValue(map, "L8CIN4"));
        row.setL8Desc(getStringValue(map, "L8DESC"));
        row.setL8Iqty(getStringValue(map, "L8IQTY"));
        row.setL8Uoms(getStringValue(map, "L8UOMS"));
        return row;
    }

    private static String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            value = map.get(key.toLowerCase());
        }
        return value != null ? String.valueOf(value).trim() : null;
    }

    public String getL8Srln() { return l8Srln; }
    public void setL8Srln(String l8Srln) { this.l8Srln = l8Srln; }

    public String getL8Citm() { return l8Citm; }
    public void setL8Citm(String l8Citm) { this.l8Citm = l8Citm; }

    public String getL8Cin1() { return l8Cin1; }
    public void setL8Cin1(String l8Cin1) { this.l8Cin1 = l8Cin1; }

    public String getL8Cin3() { return l8Cin3; }
    public void setL8Cin3(String l8Cin3) { this.l8Cin3 = l8Cin3; }

    public String getL8Cin4() { return l8Cin4; }
    public void setL8Cin4(String l8Cin4) { this.l8Cin4 = l8Cin4; }

    public String getL8Desc() { return l8Desc; }
    public void setL8Desc(String l8Desc) { this.l8Desc = l8Desc; }

    public String getL8Iqty() { return l8Iqty; }
    public void setL8Iqty(String l8Iqty) { this.l8Iqty = l8Iqty; }

    public String getL8Uoms() { return l8Uoms; }
    public void setL8Uoms(String l8Uoms) { this.l8Uoms = l8Uoms; }

    public String getL8Itd1() { return l8Itd1; }
    public void setL8Itd1(String l8Itd1) { this.l8Itd1 = l8Itd1; }

    public String getL8Itd3() { return l8Itd3; }
    public void setL8Itd3(String l8Itd3) { this.l8Itd3 = l8Itd3; }

    public String getL8Itd4() { return l8Itd4; }
    public void setL8Itd4(String l8Itd4) { this.l8Itd4 = l8Itd4; }

    public String getL8Qty1() { return l8Qty1; }
    public void setL8Qty1(String l8Qty1) { this.l8Qty1 = l8Qty1; }

    public String getL8Qty3() { return l8Qty3; }
    public void setL8Qty3(String l8Qty3) { this.l8Qty3 = l8Qty3; }

    public String getL8Qty4() { return l8Qty4; }
    public void setL8Qty4(String l8Qty4) { this.l8Qty4 = l8Qty4; }
}

