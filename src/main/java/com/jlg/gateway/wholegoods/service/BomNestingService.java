package com.jlg.gateway.wholegoods.service;

import com.jlg.gateway.wholegoods.dto.bom.BomNodeDTO;
import com.jlg.gateway.wholegoods.dto.bom.BomRowDTO;
import com.jlg.gateway.wholegoods.vo.PickListDbResponseVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service to convert flat level-based BOM data into a clean nested JSON structure.
 *
 * Input: Flat list of BOM rows with level fields (L8CIN4, L8CIN3, L8CIN1, L8CITM, L8SRLN)
 * Output: Nested BOM structure with parent-child relationships
 */
@Service
public class BomNestingService {

    private static final Logger LOG = LoggerFactory.getLogger(BomNestingService.class);

    // Level field configuration: field name -> level number
    // Level numbers are arbitrary but must be increasing for deeper levels
    private static final List<LevelField> LEVEL_FIELDS = Arrays.asList(
            new LevelField("L8CIN4", 5),  // deepest level
            new LevelField("L8CIN3", 4),
            new LevelField("L8CIN1", 3),
            new LevelField("L8CITM", 2),
            new LevelField("L8SRLN", 1)   // top-level identifier
    );

    private static final int FALLBACK_LEVEL = 99;
    private static final String UNASSIGNED_GROUP = "UNASSIGNED";

    /**
     * Convert a list of flat BOM rows into nested structure.
     *
     * @param rows List of flat BOM rows
     * @return List of nested BOM assemblies (or single assembly if only one top-level)
     */
    public List<BomNodeDTO> convertToNested(List<BomRowDTO> rows) {
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }

        // Group rows by top-level L8SRLN
        Map<String, List<BomRowDTO>> groups = groupByTopLevel(rows);

        // Build nested structure for each group
        List<BomNodeDTO> assemblies = new ArrayList<>();
        for (Map.Entry<String, List<BomRowDTO>> entry : groups.entrySet()) {
            String topLevelId = entry.getKey();
            List<BomRowDTO> groupRows = entry.getValue();

            BomNodeDTO assembly;
            if (topLevelId == null || topLevelId.isEmpty()) {
                assembly = buildNestedForGroup(groupRows, UNASSIGNED_GROUP);
            } else {
                assembly = buildNestedForGroup(groupRows, topLevelId);
            }
            assemblies.add(assembly);
        }

        // Clean all nodes
        return assemblies.stream()
                .map(this::cleanNodeRecursive)
                .collect(Collectors.toList());
    }

    /**
     * Convert PickListDbResponseVO to nested BOM structure.
     *
     * @param pickListResponse The PickListDbResponseVO containing flat BOM data
     * @return List of nested BOM assemblies
     */
    public List<BomNodeDTO> convertFromPickListDbResponse(PickListDbResponseVO pickListResponse) {
        if (pickListResponse == null || pickListResponse.getParts() == null || pickListResponse.getParts().isEmpty()) {
            LOG.warn("PickListDbResponseVO is null or has no parts");
            return Collections.emptyList();
        }

        LOG.info("Converting {} parts from PickListDbResponseVO", pickListResponse.getParts().size());

        // Log the first row's keys for debugging
        if (!pickListResponse.getParts().isEmpty()) {
            Map<String, String> firstRow = pickListResponse.getParts().get(0);
            LOG.info("First row keys: {}", firstRow.keySet());
            LOG.info("First row values: {}", firstRow);
        }

        // Convert Map<String, String> to BomRowDTO
        List<BomRowDTO> rows = pickListResponse.getParts().stream()
                .map(this::mapToBomRowDTO)
                .collect(Collectors.toList());

        // Log the first mapped row for debugging
        if (!rows.isEmpty()) {
            BomRowDTO firstMappedRow = rows.get(0);
            LOG.info("First mapped row - serialNumber: {}, componentItemNumber: {}, componentPart1: {}, componentPart3: {}, componentPart4: {}, desc: {}",
                firstMappedRow.getL8Srln(), firstMappedRow.getL8Citm(), firstMappedRow.getL8Cin1(),
                firstMappedRow.getL8Cin3(), firstMappedRow.getL8Cin4(), firstMappedRow.getL8Desc());
        }

        return convertToNested(rows);
    }

    /**
     * Map a single Map<String, String> entry to BomRowDTO.
     * The map uses property names from metaData mapping:
     * - serialNumber (from l8srln)
     * - componentItemNumber (from l8citm)
     * - componentPart1Number (from l8cin1)
     * - componentPart3Number (from l8cin3)
     * - componentPart4Number (from l8cin4)
     * - partDescription (from l8desc)
     * - quantity (from l8iqty)
     * - uom (from l8uoms)
     * - componentPart1Description, componentPart1Quantity (from l8itd1, l8qty1)
     * - componentPart3Description, componentPart3Quantity (from l8itd3, l8qty3)
     * - componentPart4Description, componentPart4Quantity (from l8itd4, l8qty4)
     */
    private BomRowDTO mapToBomRowDTO(Map<String, String> map) {
        BomRowDTO row = new BomRowDTO();
        row.setL8Srln(getStringValue(map, "serialNumber"));
        row.setL8Citm(getStringValue(map, "componentItemNumber"));
        row.setL8Cin1(getStringValue(map, "componentPart1Number"));
        row.setL8Cin3(getStringValue(map, "componentPart3Number"));
        row.setL8Cin4(getStringValue(map, "componentPart4Number"));
        row.setL8Desc(getStringValue(map, "partDescription"));
        row.setL8Iqty(getStringValue(map, "quantity"));
        row.setL8Uoms(getStringValue(map, "uom"));
        // Level-specific descriptions and quantities
        row.setL8Itd1(getStringValue(map, "componentPart1Description"));
        row.setL8Qty1(getStringValue(map, "componentPart1Quantity"));
        row.setL8Itd3(getStringValue(map, "componentPart3Description"));
        row.setL8Qty3(getStringValue(map, "componentPart3Quantity"));
        row.setL8Itd4(getStringValue(map, "componentPart4Description"));
        row.setL8Qty4(getStringValue(map, "componentPart4Quantity"));
        return row;
    }

    /**
     * Get string value from map.
     */
    private String getStringValue(Map<String, String> map, String key) {
        String value = map.get(key);
        return value != null ? value.trim() : null;
    }

    /**
     * Group rows by their top-level identifier (L8SRLN).
     */
    private Map<String, List<BomRowDTO>> groupByTopLevel(List<BomRowDTO> rows) {
        Map<String, List<BomRowDTO>> groups = new LinkedHashMap<>();

        for (BomRowDTO row : rows) {
            String topLevel = row.getL8Srln();
            if (topLevel == null) {
                topLevel = "";
            }
            topLevel = topLevel.trim();

            groups.computeIfAbsent(topLevel, k -> new ArrayList<>()).add(row);
        }

        return groups;
    }

    /**
     * Build nested tree for a group of rows belonging to a single top-level identifier.
     */
    private BomNodeDTO buildNestedForGroup(List<BomRowDTO> rows, String topLevelId) {
        BomNodeDTO root = new BomNodeDTO();
        root.setPartNumber(topLevelId);
        root.setDescription("Top Level Item " + topLevelId);

        Deque<BomNodeDTO> stack = new ArrayDeque<>();
        Deque<Integer> stackLevels = new ArrayDeque<>();

        stack.push(root);
        stackLevels.push(1);

        for (BomRowDTO row : rows) {
            int level = detectLevel(row);
            BomNodeDTO node = makeNodeFromRow(row);

            // If level is fallback (no component fields), attach to current top of stack
            if (level == FALLBACK_LEVEL) {
                stack.peek().addChild(node);
                continue;
            }

            // Pop until we find a parent level strictly less than current level
            while (!stackLevels.isEmpty() && stackLevels.peek() >= level) {
                stack.pop();
                stackLevels.pop();
            }

            // Attach node to current parent (or root if stack empty)
            BomNodeDTO parent = stack.isEmpty() ? root : stack.peek();
            parent.addChild(node);

            // Push node onto stack
            stack.push(node);
            stackLevels.push(level);
        }

        return root;
    }

    /**
     * Detect the level of a row based on populated level fields.
     */
    private int detectLevel(BomRowDTO row) {
        // Check from deepest to top (L8CIN4 -> L8CIN3 -> L8CIN1 -> L8CITM)
        if (isNotEmpty(row.getL8Cin4())) {
            return 5;
        }
        if (isNotEmpty(row.getL8Cin3())) {
            return 4;
        }
        if (isNotEmpty(row.getL8Cin1())) {
            return 3;
        }
        if (isNotEmpty(row.getL8Citm())) {
            return 2;
        }

        // If none of the component fields are populated, treat as fallback leaf
        return FALLBACK_LEVEL;
    }

    /**
     * Detect the part number from the row (deepest populated field wins).
     */
    private String detectPartNumber(BomRowDTO row) {
        // Prefer the deepest populated field
        if (isNotEmpty(row.getL8Cin4())) {
            return row.getL8Cin4().trim();
        }
        if (isNotEmpty(row.getL8Cin3())) {
            return row.getL8Cin3().trim();
        }
        if (isNotEmpty(row.getL8Cin1())) {
            return row.getL8Cin1().trim();
        }
        if (isNotEmpty(row.getL8Citm())) {
            return row.getL8Citm().trim();
        }
        if (isNotEmpty(row.getL8Srln())) {
            return row.getL8Srln().trim();
        }
        return "";
    }

    /**
     * Create a BOM node from a row.
     * Uses L8DESC and L8IQTY as primary source for description and quantity.
     * Falls back to level-specific fields if primary fields are empty.
     */
    private BomNodeDTO makeNodeFromRow(BomRowDTO row) {
        BomNodeDTO node = new BomNodeDTO();
        node.setPartNumber(detectPartNumber(row));

        // Primary: use L8DESC and L8IQTY for all levels
        String description = row.getL8Desc() != null ? row.getL8Desc() : "";
        String quantity = row.getL8Iqty();
        String uom = row.getL8Uoms() != null ? row.getL8Uoms() : "";

        // Fallback: if primary description is empty, try level-specific fields
        if (!isNotEmpty(description)) {
            if (isNotEmpty(row.getL8Cin4()) && isNotEmpty(row.getL8Itd4())) {
                description = row.getL8Itd4();
            } else if (isNotEmpty(row.getL8Cin3()) && isNotEmpty(row.getL8Itd3())) {
                description = row.getL8Itd3();
            } else if (isNotEmpty(row.getL8Cin1()) && isNotEmpty(row.getL8Itd1())) {
                description = row.getL8Itd1();
            }
        }

        // Fallback: if primary quantity is empty, try level-specific fields
        if (!isNotEmpty(quantity)) {
            if (isNotEmpty(row.getL8Cin4()) && isNotEmpty(row.getL8Qty4())) {
                quantity = row.getL8Qty4();
            } else if (isNotEmpty(row.getL8Cin3()) && isNotEmpty(row.getL8Qty3())) {
                quantity = row.getL8Qty3();
            } else if (isNotEmpty(row.getL8Cin1()) && isNotEmpty(row.getL8Qty1())) {
                quantity = row.getL8Qty1();
            }
        }

        node.setDescription(description);
        node.setUom(uom);

        // Parse quantity
        if (isNotEmpty(quantity)) {
            try {
                node.setQuantity(Integer.parseInt(quantity.trim()));
            } catch (NumberFormatException e) {
                // Try parsing as double and convert to int
                try {
                    node.setQuantity((int) Double.parseDouble(quantity.trim()));
                } catch (NumberFormatException e2) {
                    LOG.warn("Could not parse quantity: {}", quantity);
                }
            }
        }

        return node;
    }

    /**
     * Clean a node recursively, removing empty/null fields.
     */
    private BomNodeDTO cleanNodeRecursive(BomNodeDTO node) {
        BomNodeDTO clean = new BomNodeDTO();

        clean.setPartNumber(node.getPartNumber() != null ? node.getPartNumber() : "");
        clean.setDescription(node.getDescription() != null ? node.getDescription() : "");
        clean.setQuantity(node.getQuantity()); // null is OK, will be excluded by JsonInclude
        clean.setUom(node.getUom() != null ? node.getUom() : "");

        // Recursively clean children
        List<BomNodeDTO> cleanChildren = new ArrayList<>();
        if (node.getChildren() != null) {
            for (BomNodeDTO child : node.getChildren()) {
                cleanChildren.add(cleanNodeRecursive(child));
            }
        }
        clean.setChildren(cleanChildren);

        return clean;
    }

    /**
     * Check if a string is not empty.
     */
    private boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Helper class to hold level field configuration.
     */
    private static class LevelField {
        final String fieldName;
        final int level;

        LevelField(String fieldName, int level) {
            this.fieldName = fieldName;
            this.level = level;
        }
    }
}

