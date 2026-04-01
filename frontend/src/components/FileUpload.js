import React, { useRef } from 'react';

function FileUpload({ label, onFileSelect, selectedFile, accept }) {
  const inputRef = useRef(null);

  const handleChange = (e) => {
    const file = e.target.files[0];
    if (file) onFileSelect(file);
  };

  const handleClick = () => {
    inputRef.current.click();
  };

  return (
    <div className="file-upload-card">
      <div className="file-upload-label">{label}</div>
      <button className="file-upload-btn" onClick={handleClick} type="button">
        Choose CSV File
      </button>
      <input
        ref={inputRef}
        type="file"
        accept={accept || '.csv'}
        onChange={handleChange}
        style={{ display: 'none' }}
      />
      <div className={`file-name ${selectedFile ? 'file-name--selected' : ''}`}>
        {selectedFile ? selectedFile.name : 'No file selected'}
      </div>
    </div>
  );
}

export default FileUpload;
