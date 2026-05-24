const mongoose = require("mongoose");

const ReportSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: "User", required: true },
  dateFrom: { type: Date, required: true },
  dateTill: { type: Date, required: true },
  reportText: { type: String, required: true }
});

module.exports = mongoose.model("Report", ReportSchema);
