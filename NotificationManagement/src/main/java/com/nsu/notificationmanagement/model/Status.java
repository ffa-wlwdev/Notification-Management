package com.nsu.notificationmanagement.model;

public enum Status {
    QUEUED,   // stored, waiting / visible
    READ,     // recipient has read it
    SKIPPED   // stored, but the recipient's preferences block this channel
}