import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomString, randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';

export const options = {
    stages: [
        { duration: '30s', target: 50 },
        { duration: '1m', target: 100 },
        { duration: '30s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<500'],
        http_req_failed: ['rate<0.01'],
    },
};

const BASE_URL = 'http://products-api:8080';

export function setup() {
    const productName = `PerfTestProduct-${randomString(10)}`;

    const createProductRes = http.post(`${BASE_URL}/products`, JSON.stringify({
        name: productName,
        description: 'Product created for k6 performance test'
    }), {
        headers: { 'Content-Type': 'application/json' },
    });

    let productId = null;
    if (createProductRes.status === 201) {
        productId = createProductRes.json('id');
    }

    return { productId: productId || 1 };
}

export default function productPrice(data) {
    const productId = data.productId;

    const today = new Date().toISOString().split('T')[0];
    const getActivePriceRes = http.get(`${BASE_URL}/products/${productId}/prices?date=${today}`);

    check(getActivePriceRes, {
        'getActivePrice status is 200 or 404': (r) => r.status === 200 || r.status === 404,
    });

    if (Math.random() < 0.1) {
        const startDay = randomIntBetween(10, 20);
        const requestBody = JSON.stringify({
            value: (Math.random() * 100).toFixed(2),
            initDate: `2099-01-${startDay < 10 ? '0' + startDay : startDay}`
        });

        const addPriceRes = http.post(`${BASE_URL}/products/${productId}/prices`, requestBody, {
            headers: { 'Content-Type': 'application/json' },
        });

        check(addPriceRes, {
            'addPrice status is 201 or 409 or 422': (r) => r.status === 201 || r.status === 409 || r.status === 422,
        });
    }

    const getHistoryRes = http.get(`${BASE_URL}/products/${productId}/prices`);

    check(getHistoryRes, {
        'getHistory status is 200': (r) => r.status === 200,
    });

    sleep(1);
}
