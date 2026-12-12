/**
 * Local controlled HTTP mock server for running JMeter Load & Stress plans safely
 * without impacting public https://academybugs.com/ servers.
 */
const http = require('http');

const PORT = Number(process.env.MOCK_PORT || 8089);
let activeRequests = 0;

const routes = {
  '/': '<html><head><title>AcademyBugs.com</title></head><body><h1>Examples of Bugs</h1></body></html>',
  '/find-bugs/': '<html><head><title>Find Bugs</title></head><body><ul><li>DNK Yellow Shoes</li><li>Fall Coat</li></ul></body></html>',
  '/store/dnk-yellow-shoes/': '<html><head><title>DNK Yellow Shoes</title></head><body><h1>DNK Yellow Shoes</h1><span>$45.00</span></body></html>',
  '/store/fall-coat/': '<html><head><title>Fall Coat</title></head><body><h1>Fall Coat</h1><span>$169.95</span></body></html>',
  '/my-cart/': '<html><head><title>My Cart</title></head><body><div id="wpeasycart_cart_holder">Cart Ready</div></body></html>'
};

const server = http.createServer((req, res) => {
  activeRequests += 1;
  const path = (req.url || '/').split('?')[0];
  const simulatedLatencyMs = 20 + activeRequests * 12;

  setTimeout(() => {
    activeRequests = Math.max(0, activeRequests - 1);
    const body = routes[path];
    if (body) {
      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
      res.end(body);
    } else {
      res.writeHead(404, { 'Content-Type': 'text/plain' });
      res.end('Not Found');
    }
  }, simulatedLatencyMs);
});

server.listen(PORT, '127.0.0.1', () => {
  console.log(`AcademyBugs controlled JMeter mock server listening on http://127.0.0.1:${PORT}`);
});
