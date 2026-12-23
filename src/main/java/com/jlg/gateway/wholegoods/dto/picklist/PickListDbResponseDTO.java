package com.jlg.gateway.wholegoods.dto.picklist;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PickListDbResponseDTO {
    private List<Map<String, String>> resultSet;

    public List<Map<String, String>> getResultSet() {
        if(resultSet ==  null){
            resultSet = new ArrayList<>();
        }
        return resultSet;
    }

    public void setResultSet(List<Map<String, String>> resultSet) {
        this.resultSet = resultSet;
    }
}
