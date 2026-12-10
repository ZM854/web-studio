import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path


JAVA_MODULE = Path(__file__).resolve().parents[3]
ROOT = JAVA_MODULE.parent
JAR = JAVA_MODULE / "target/web-studio-1.0-SNAPSHOT.jar"
COMPLETE_ORDER = ROOT / "data/service-centers.json"
INCOMPLETE_ORDER = ROOT / "data/incomplete-brief.json"


class CliParityTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        if not JAR.is_file():
            raise FileNotFoundError(f"Сначала соберите JAR командой mvn -f java/pom.xml package: {JAR}")

    def setUp(self):
        directory = tempfile.TemporaryDirectory()
        self.addCleanup(directory.cleanup)
        self.input_file = Path(directory.name) / "order.json"

    def run_both(self, input_file):
        commands = (
            ("Python", [sys.executable, ROOT / "python/main.py"]),
            ("Java", ["java", "-jar", JAR]),
        )
        for language, command in commands:
            result = subprocess.run(
                [*command, input_file],
                cwd=ROOT,
                env={**os.environ, "PYTHONIOENCODING": "utf-8"},
                capture_output=True,
                encoding="utf-8",
                timeout=15,
            )
            yield language, result

    def assert_complete_order(self, input_file):
        estimates = {}
        for language, result in self.run_both(input_file):
            with self.subTest(language=language):
                self.assertEqual(result.returncode, 0, result.stderr)
                self.assertEqual(result.stderr, "")
                estimates[language] = json.loads(result.stdout)

        if len(estimates) == 2:
            self.assertEqual(estimates["Python"], estimates["Java"])
            estimate = estimates["Java"]
            self.assertEqual(estimate["total_minutes"], 525)
            self.assertEqual(
                [(row["work_code"], row["line_minutes"]) for row in estimate["items"]],
                [("structure", 120), ("branch_template", 180), ("branch_content", 135), ("request_form", 90)],
            )

    def assert_error(self, input_file, code, *, lines=None, prefix=None):
        for language, result in self.run_both(input_file):
            with self.subTest(language=language):
                self.assertEqual(result.returncode, code, result.stderr)
                self.assertEqual(result.stdout, "")
                if lines is not None:
                    self.assertEqual(result.stderr.splitlines(), lines)
                else:
                    self.assertTrue(result.stderr.startswith(prefix), result.stderr)

    def test_complete_order(self):
        self.assert_complete_order(COMPLETE_ORDER)

    def test_complete_order_with_bom(self):
        self.input_file.write_text(COMPLETE_ORDER.read_text(encoding="utf-8-sig"), encoding="utf-8-sig")
        self.assert_complete_order(self.input_file)

    def test_incomplete_brief(self):
        self.assert_error(INCOMPLETE_ORDER, 1, lines=[
            "customer.contact: укажите контакт заказчика",
            "brief.form_recipient: укажите получателя заявок",
        ])

    def test_unknown_work_code_after_valid_positions(self):
        order = json.loads(COMPLETE_ORDER.read_text(encoding="utf-8-sig"))
        order["work_items"][2]["work_code"] = "unknown"
        self.input_file.write_text(json.dumps(order, ensure_ascii=False), encoding="utf-8")
        self.assert_error(self.input_file, 1, lines=["Позиция 3: неизвестный код работы «unknown»"])

    def test_missing_file(self):
        self.assert_error(self.input_file, 2, prefix="Не удалось прочитать файл:")

    def test_malformed_json(self):
        self.input_file.write_bytes(b'{"customer":')
        self.assert_error(self.input_file, 2, prefix="Ошибка JSON:")

    def test_non_object_root(self):
        self.input_file.write_bytes(b"[]")
        self.assert_error(self.input_file, 2, lines=["Заказ должен быть JSON-объектом."])
