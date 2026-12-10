package com.mst.alerthub.common.model;

/** The 10 permissions from the spec. Names match the role table. */
public enum Permission {
    createAction,
    updateAction,
    deleteAction,
    createMetric,
    updateMetric,
    deleteMetric,
    triggerScan,
    triggerProcess,
    triggerEvaluation,
    read
}
