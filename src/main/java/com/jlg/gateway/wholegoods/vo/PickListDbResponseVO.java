package com.jlg.gateway.wholegoods.vo;

import java.util.List;
import java.util.Map;

public class PickListDbResponseVO {
    private List<Map<String, String>> parts;

    public List<Map<String, String>> getParts() {
        return parts;
    }

    public void setParts(List<Map<String, String>> parts) {
        this.parts = parts;
    }
}
