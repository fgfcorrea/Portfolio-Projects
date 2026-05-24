    // jest.config.js
    module.exports = {
      testEnvironment: 'node', // Use Node.js environment for backend tests
      testMatch: [
        '**/__tests__/**/*.acceptance.test.js', // Jest will look for test files ending with .acceptance.test.js in __tests__ folders
      ],
      setupFilesAfterEnv: ['<rootDir>/__tests__/setup.js'], // Path to a setup file that runs before all tests
      collectCoverage: false, // Set to true if you want code coverage reports
      coveragePathIgnorePatterns: [
        '/node_modules/',
        '/__tests__/',
      ],
      clearMocks: true, // Automatically clear mock calls and instances between tests
      forceExit: true, // Force Jest to exit after all tests, even if open handles exist
      detectOpenHandles: true, // Helps debug why forceExit might be needed
    };
    