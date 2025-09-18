package com.fileconverter.service;

import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

public class CustomPDFTextStripper extends PDFTextStripper {
    private final StringBuilder result = new StringBuilder();
    private float lastY = -1;
    private float lastX = -1;
    private float fontSize = -1;
    private static final float SPACE_THRESHOLD = 1.0f;
    private static final float LINE_THRESHOLD = 2.0f;

    public CustomPDFTextStripper() throws IOException {
        super();
    }

    @Override
    protected void writeString(String text, List<TextPosition> textPositions) throws IOException {
        if (textPositions.isEmpty()) {
            return;
        }

        TextPosition firstPos = textPositions.get(0);
        TextPosition lastPos = textPositions.get(textPositions.size() - 1);

        float currentY = firstPos.getY();
        float currentX = firstPos.getX();
        float currentFontSize = firstPos.getFontSize();

        // 检查是否需要添加换行
        if (lastY != -1) {
            // 如果Y坐标变化较大，说明是新的一行
            if (Math.abs(currentY - lastY) > LINE_THRESHOLD) {
                result.append("\n");
            } 
            // 如果在同一行但X坐标明显增加，可能是单词间空格
            else if (Math.abs(currentY - lastY) < LINE_THRESHOLD && currentX > lastX) {
                // 检查间距是否足够大，以确定是否需要添加空格
                float expectedX = lastX + lastPos.getWidth();
                if (currentX - expectedX > SPACE_THRESHOLD) {
                    result.append(" ");
                }
            }
        }

        result.append(text);
        lastY = currentY;
        lastX = currentX + lastPos.getWidth();
        fontSize = currentFontSize;
    }

    public String getText() {
        return result.toString();
    }
}