package com.xxl.operate.log.service;

import de.danielbechler.diff.node.DiffNode;

/**
 * @author xxl
 * @date 2026/1/15 11:34
 */
public interface IDiffItemsToLogContentService {
    String toLogContent(DiffNode diffNode, final Object o1, final Object o2);
}
