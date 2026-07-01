# Shelter CSV Import and Report

Java application for processing shelter intake data from CSV, validating records, storing them in collections, performing analytics using streams, and generating a structured report.

## Overview

This project reads shelter intake data from a CSV file, validates each row, stores valid records in memory, and generates a statistical report based on the processed data.

The application demonstrates:

- CSV parsing and validation
- Java Collections usage
- Stream-based data processing
- File I/O operations
- Clean service-based architecture

## Features

### Data Import
- Parses shelter intake CSV file
- Validates each row before processing
- Skips malformed entries with SLF4J warning logs
- Handles blank age as unknown
- Rejects non-numeric age values
- Parses date format: dd.MM.yyyy

### Data Storage
The application builds and uses:

- List of all animals
- Set of unique species
- Map of animals grouped by species
- List of animals requiring vet input

### Analytics
Using Java Streams, the application calculates:

- Total imported and skipped records
- Unique species list
- Per-species statistics:
  - total animals
  - vaccinated count
  - oldest animal per species (excluding unknown ages)
- Animals requiring vet attention

### Report Generation
Generates output file:
