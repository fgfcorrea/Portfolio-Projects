import * as http from 'k6/http';
import { check, sleep } from 'k6';

const API_BASE_URL = __ENV.API_BASE_URL;
const FRONTEND_BASE_URL = __ENV.FRONTEND_BASE_URL;


function generateUniqueNineDigitNumber() {
  // Combine current timestamp, VU, ITER, and a large random number
  // to create a very long string that is highly unique.
  const uniqueSeed = `${Date.now()}${__VU}${__ITER}${Math.floor(Math.random() * 1000000000)}`;
  let numStr = uniqueSeed.substring(uniqueSeed.length - 9); 

  let finalNum = parseInt(numStr, 10);
  if (finalNum < 100000000 || finalNum === 0) { // If it's not a 9-digit number or is 0
    finalNum = 100000000 + (finalNum % 900000000); // Make it 9 digits by adding 100M, modulo 900M to keep range
    
    if (finalNum === 0) finalNum = 100000000;
  }
  return finalNum;
}


function generateUniqueTelemovelNumber() {
  const prefixes = ['91', '92', '93', '96'];
  const prefix = prefixes[Math.floor(Math.random() * prefixes.length)];

  const random7Digits = Math.floor(Math.random() * 9000000) + 1000000; 
  
  return parseInt(`${prefix}${random7Digits}`, 10);
}



export const options = {
  scenarios: {
    load_test: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '1m', target: 80 },
        { duration: '2m', target: 80 },
        { duration: '1m', target: 0 },
      ],
      gracefulRampDown: '30s',  
      gracefulStop: '30s',      
    },
  },
 thresholds: {
    'http_req_duration{status:200}': ['p(90)<300', 'p(95)<600', 'max<1000'],
    'http_req_duration{status:201}': ['p(90)<300', 'p(95)<600'],
    'http_req_failed': ['rate<0.01'],
  },
};

export default function () {
  let res = http.get(FRONTEND_BASE_URL);
  check(res, { 'Homepage status is 200': (r) => r.status === 200 });
  sleep(1); 

  res = http.get(`${API_BASE_URL}/health`);
  check(res, { 'API health status is 200': (r) => r.status === 200 });
  sleep(1);


  const uniqueNif = generateUniqueNineDigitNumber();
  const uniqueNic = generateUniqueNineDigitNumber(); 
  const uniqueTelemovel = generateUniqueTelemovelNumber();
  const uniqueEmail = `user_${uniqueNif}@k6test.com`; 

  const registerPayload = JSON.stringify({ 
    name: 'K6 Test User', 
    email: uniqueEmail, 
    password: 'password123',
    nif: uniqueNif, 
    nic: uniqueNic,
    sexo: 'masculino', 
    telemovel: uniqueTelemovel, 
    dataNascimento: '1990-01-01', 
    morada: 'Rua do Teste K6, 1'
  });
  const commonHeaders = { 'Content-Type': 'application/json' };

  res = http.post(`${API_BASE_URL}/register`, registerPayload, { headers: commonHeaders });
  check(res, { 'Register status is 201/400': (r) => r.status === 201 || r.status === 400 });
  sleep(1);

  const loginPayload = JSON.stringify({ email: 'fc54977@alunos.fc.ul.pt', password: 'password123' }); 
  res = http.post(`${API_BASE_URL}/login`, loginPayload, { headers: commonHeaders });
  check(res, { 'Login status is 200': (r) => r.status === 200 });
  
  sleep(1);

  res = http.get(`${API_BASE_URL}/search?query=Smartphone`);
  check(res, { 'Search status is 200': (r) => r.status === 200 });
  sleep(1);
}
