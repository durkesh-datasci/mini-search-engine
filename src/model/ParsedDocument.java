package model;

// Using a record again because this object's only job is to hold data immutably.
public record ParsedDocument(String url, String title, String content) {}