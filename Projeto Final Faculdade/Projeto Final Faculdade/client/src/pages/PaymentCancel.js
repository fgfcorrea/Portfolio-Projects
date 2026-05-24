import React from 'react';
import { Link } from 'react-router-dom';

const PaymentCancel = () => {
  return (
    <div className="container mt-5">
      <div className="row justify-content-center">
        <div className="col-md-8">
          <div className="card">
            <div className="card-header bg-warning text-white">
              <h4>Payment Cancelled</h4>
            </div>
            <div className="card-body text-center">
              <h2>Your payment was cancelled</h2>
              <p className="lead">You have cancelled the payment process.</p>
              <div className="mt-4">
                <Link to="/checkout" className="btn btn-primary me-3">
                  Return to Checkout
                </Link>
                <Link to="/" className="btn btn-outline-secondary">
                  Continue Shopping
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PaymentCancel;