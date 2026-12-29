//package com.example.huffmsnproject;

import java.nio.ByteBuffer;

public class HuffmanCharCode {
    private final huffmanTreeBuilder treeBuilder = new huffmanTreeBuilder();

    byte[] compress(String text) {
        int charCount = text.length();
        if (charCount == 0) {
            return ByteBuffer.allocate(Integer.BYTES).putInt(0).array();
        }

        CharFrequencyMap freqMap = treeBuilder.buildFrequencyTable(text);
        Node root = treeBuilder.buildTree(freqMap);
        CharCodeMap codes = treeBuilder.generateCodeTable(root);

        int entryCount = freqMap.size();
        char[] ks = freqMap.getKeys();
        int[] vs = freqMap.getValues();

        int headerBytes = Integer.BYTES * 2 + entryCount * (Character.BYTES + Integer.BYTES);
        ByteBuffer out = ByteBuffer.allocate(headerBytes + charCount * 2 + 8);

        out.putInt(charCount);
        out.putInt(entryCount);
        for (int i = 0; i < entryCount; i++) {
            out.putChar(ks[i]);
            out.putInt(vs[i]);
        }

        int currentByte = 0;
        int bitCount = 0;

        for (int i = 0; i < charCount; i++) {
            String code = codes.get(text.charAt(i));
            for (int j = 0; j < code.length(); j++) {
                currentByte = (currentByte << 1) | (code.charAt(j) == '1' ? 1 : 0);
                bitCount++;
                if (bitCount == 8) {
                    out.put((byte) currentByte);
                    currentByte = 0;
                    bitCount = 0;
                }
            }
        }

        if (bitCount > 0) {
            currentByte <<= (8 - bitCount);
            out.put((byte) currentByte);
        }

        byte[] result = new byte[out.position()];
        out.flip();
        out.get(result);
        return result;
    }

    String decompress(byte[] compressed) {
        ByteBuffer in = ByteBuffer.wrap(compressed);
        int charCount = in.getInt();
        if (charCount == 0) {
            return "";
        }

        int entryCount = in.getInt();
        CharFrequencyMap freqMap = new CharFrequencyMap(entryCount);
        for (int i = 0; i < entryCount; i++) {
            char ch = in.getChar();
            int freq = in.getInt();
            freqMap.put(ch, freq);
        }

        Node root = treeBuilder.buildTree(freqMap);
        StringBuilder decoded = new StringBuilder(charCount);
        Node current = root;

        while (in.hasRemaining() && decoded.length() < charCount) {
            int byteVal = in.get() & 0xFF;
            for (int bitPos = 7; bitPos >= 0 && decoded.length() < charCount; bitPos--) {
                int bit = (byteVal >> bitPos) & 1;
                current = (bit == 0) ? current.getLeft() : current.getRight();

                if (current.isLeaf()) {
                    decoded.append(current.getSymbol());
                    current = root;
                }
            }
        }

        return decoded.toString();
    }
}
