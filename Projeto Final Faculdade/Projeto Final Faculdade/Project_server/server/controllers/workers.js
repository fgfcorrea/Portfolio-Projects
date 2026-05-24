const Product = require("../models/Product");
const User = require('../models/User');
const Charity = require ("../models/Charity");
const Report = require("../models/Reports");


async function addWorker(req, res) {
    const { userId, numFuncionario } = req.body;

  try {
    // Verifica se já existe um user com esse número de funcionário
    const existingWorker = await User.findOne({ numFuncionario });
    if (existingWorker) {
      return res.status(400).json({ message: "Número de funcionário já existe" });
    }

    const user = await User.findById(userId);
    if (!user) return res.status(404).json({ message: "User não encontrado" });

    user.numFuncionario = numFuncionario;
    await user.save();

    res.json({ success: true, message: "Funcionário adicionado", user });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
}

async function deleteWorker(req, res) {
    const { userId } = req.body;

  try {
    const user = await User.findById(userId);
    if (!user) return res.status(404).json({ message: "User não encontrado" });

    user.numFuncionario = null;
    await user.save();

    res.json({ success: true, message: "Funcionário removido", user });
  } catch (error) {
    res.status(500).json({ success: false, message: error.message });
  }
}

async function createReport(req, res) {
  try {
      const { dateFrom, dateTill, reportText } = req.body;
      const { userId } = req.user; // Fetching userId from the authenticated user object

      // Verifica se o usuário existe
      const user = await User.findById(userId);
      if (!user) {
          return res.status(404).json({ success: false, message: "Usuário não encontrado" });
      }

      // Cria o relatório
      const newReport = new Report({
          userId,
          dateFrom,
          dateTill,
          reportText
      });

      // Salva no banco de dados
      await newReport.save();

      res.status(201).json({ success: true, message: "Relatório criado com sucesso", report: newReport });
  } catch (error) {
      res.status(500).json({ success: false, message: error.message });
  }
}

async function getReports(req, res) {
  try {
    const { userId } = req.user;
    
    // Fetch all reports (you might want to add pagination later)
    const reports = await Report.find({}).sort({ createdAt: -1 });
    
    res.status(200).json(reports);
  } catch (error) {
    console.error('Error fetching reports:', error);
    res.status(500).json({ success: false, message: error.message });
  }
}

async function createCharityEvent(req, res) {
    try {
        const { organizer, donors, entity, equipmentList, dateLimit } = req.body;
    
        if (!organizer || !donors || !entity || !equipmentList || !dateLimit) {
          return res.status(400).json({ success: false, message: "Todos os campos são obrigatórios" });
        }
    
        // Verifica a lista de equipamentos
        if (!Array.isArray(equipmentList) || equipmentList.length === 0) {
          return res.status(400).json({ success: false, message: "A lista de equipamentos deve ser um array não vazio" });
        }
    
        // Cria o evento de caridade
        const charityEvent = new Charity({
          organizer,
          donors,
          entity,
          equipmentList,
          dateLimit,
        });
    
        await charityEvent.save();
    
        return res.status(201).json({
          success: true,
          message: "Evento de caridade criado com sucesso!",
          charityEvent,
        });
    
      } catch (error) {
        return res.status(500).json({ success: false, message: error.message });
      }
}

module.exports = { 
  addWorker, 
  deleteWorker, 
  createReport, 
  createCharityEvent,
  getReports // Add this new function
};
