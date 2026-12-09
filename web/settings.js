export default {
  "controls": [
    {
      "name": "mode",
      "label": "Request sequence",
      "value": "retry",
      "options": [
        [
          "retry",
          "Retries and over-return"
        ],
        [
          "partials",
          "Sequential partial returns"
        ],
        [
          "bulk",
          "Whole-line return"
        ]
      ]
    }
  ],
  "view": "side",
  "chart": "columns",
  "download": "refund-decisions"
};
