//package com.example.huffmsnproject;

public class huffmanTreeBuilder {
    CharFrequencyMap buildFrequencyTable(String text) {
        CharFrequencyMap freqMap = new CharFrequencyMap(Math.min(256, Math.max(16, text.length())));
        for (int i = 0; i < text.length(); i++) {
            freqMap.increment(text.charAt(i));
        }
        return freqMap;
    }

    Node buildTree(CharFrequencyMap freqMap) {
        HuffmanMinHeap pq = new HuffmanMinHeap(freqMap.size());
        char[] ks = freqMap.getKeys();
        int[] vs = freqMap.getValues();

        for (int i = 0; i < freqMap.size(); i++) {
            pq.add(new Node(ks[i], vs[i]));
        }

        if (pq.size() == 1) {
            Node only = pq.poll();
            return new Node(only.getFrequency(), only, null);
        }

        while (pq.size() > 1) {
            Node left = pq.poll();
            Node right = pq.poll();
            pq.add(new Node(left.getFrequency() + right.getFrequency(), left, right));
        }
        return pq.poll();
    }

    CharCodeMap generateCodeTable(Node root) {
        CharCodeMap codes = new CharCodeMap();
        if (root == null) {
            return codes;
        }
        if (root.isLeaf()) {
            codes.put(root.getSymbol(), "0");
            return codes;
        }
        traverse(root, "", codes);
        return codes;
    }

    private void traverse(Node node, String code, CharCodeMap codes) {
        if (node.isLeaf()) {
            codes.put(node.getSymbol(), code.isEmpty() ? "0" : code);
            return;
        }
        if (node.getLeft() != null) {
            traverse(node.getLeft(), code + "0", codes);
        }
        if (node.getRight() != null) {
            traverse(node.getRight(), code + "1", codes);
        }
    }

}

