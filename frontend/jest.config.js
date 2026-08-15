module.exports = {
    testEnvironment: 'jsdom',
    testMatch: ['**/__tests__/**/*.test.js'],
    moduleNameMapper: {
        'three': '<rootDir>/__mocks__/three.js',
    },
    clearMocks: true,
    // Allow require() in controls.js test
    transform: {},
};

