import unittest
from scenario import run


class ReturnApiTests(unittest.TestCase):
    def test_one_return_and_three_returns_conserve_the_same_paid_balance(self):
        many = run({"mode":"partials"})
        one = run({"mode":"bulk"})
        self.assertEqual([row[4] for row in many["table"]["rows"]],[866,866,867,165])
        self.assertEqual(one["table"]["rows"][0][4],2599)
        self.assertEqual(many["metrics"][0],one["metrics"][0])

    def test_duplicate_conflict_and_overreturn_have_no_refund(self):
        rows = run({"mode":"retry"})["table"]["rows"]
        self.assertEqual([row[3] for row in rows[3:6]],["Duplicate","Conflicting replay","Quantity exceeds order"])
        self.assertEqual([row[4] for row in rows[3:6]],[0,0,0])
