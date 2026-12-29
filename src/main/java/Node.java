//package com.example.huffmsnproject;

public class Node implements Comparable<Node> {
    private final int frequency;
    private Node leftNode;
    private Node rightNode;
    private Character symbol;
    private boolean leaf;

    public Node(Character symbol, int frequency) {
        this.frequency = frequency;
        this.symbol = symbol;
        leftNode = null;
        rightNode = null;
        leaf = true;
    }
    public Node( int frequency,Node leftNode, Node rightNode) {
        this.frequency = frequency;
        this.leftNode = leftNode;
        this.rightNode = rightNode;
        this.leaf = false;
        this.symbol = '\0';
    }
    boolean isLeaf(){
     return leaf;
    }
    public Character getSymbol() {
        return symbol;
    }

    public void setSymbol(Character symbol) {
        this.symbol = symbol;
    }



    public int getFrequency() {
        return frequency;
    }

    public Node getLeft() {
        return leftNode;
    }

    public void setLeft(Node leftNode) {
        this.leftNode = leftNode;
    }

    public Node getRight() {
        return rightNode;
    }

    public void setRight(Node rightNode) {
        this.rightNode = rightNode;
    }

    @Override
    public int compareTo(Node o) {
        return Integer.compare(this.getFrequency(), o.getFrequency());
    }
}

