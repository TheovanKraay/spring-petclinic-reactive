#!/bin/bash
# Simple wrapper to run CQLSH with Python 3.11
cd /home/theovk/cassandra-conversion/cassandra
export PYTHONPATH=/home/theovk/cassandra-conversion/cassandra/lib/cassandra-driver-internal-only-3.29.0.zip/cassandra-driver-3.29.0:$PYTHONPATH
python3.11 bin/cqlsh.py "$@"