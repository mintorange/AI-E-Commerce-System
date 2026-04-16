#!/bin/bash
echo "========================================"
echo "  Starting Ecommerce Backend"
echo "========================================"
cd "$(dirname "$0")"
mvn spring-boot:run
