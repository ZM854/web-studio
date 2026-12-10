# Web Studio Order Estimation

A university practice project about preparing website orders at a web studio. The Python and Java command-line tools validate a brief and estimate the effort in minutes using a work catalog. The PostgreSQL scripts demonstrate how to store orders and versioned estimates.

## Getting Started

Run the commands from the repository root. The Python version requires Python 3.8+. The Java version requires JDK 17+ and Maven.

```sh
python python/main.py data/service-centers.json

mvn -f java/pom.xml package
java -jar java/target/web-studio-1.0-SNAPSHOT.jar data/service-centers.json
```

Both tools read UTF-8 JSON. The sample order in [data/service-centers.json](data/service-centers.json) returns four estimate lines totaling 525 minutes. Use [data/incomplete-brief.json](data/incomplete-brief.json) to see validation errors.

After building the JAR, run the shared tests for both tools.

```sh
python -m unittest discover -s java/src/test/parity -v
```

## PostgreSQL

Start PostgreSQL and use a fresh database. Set `PGHOST`, `PGPORT`, or `PGUSER` if your connection differs from the defaults.

```sh
createdb web_studio_practice
psql -X -v ON_ERROR_STOP=1 -d web_studio_practice -f sql/01_schema.sql
psql -X -v ON_ERROR_STOP=1 -d web_studio_practice -f sql/02_example_data.sql
psql -X -v ON_ERROR_STOP=1 -d web_studio_practice -v order_id=1 -v version_no=1 -f sql/03_estimate_details.sql
psql -X -v ON_ERROR_STOP=1 -d web_studio_practice -f sql/04_check_constraints.sql
```

The example query returns 525 minutes. The constraint checks roll back their changes.
